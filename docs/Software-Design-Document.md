# Software Design Document – DHL EFRIS Integrator

**Document Version:** 1.0  
**Product:** DHL EFRIS Integrator (Api Document Service)  
**Artifact:** DHL-EFRIS-LINK  
**Application Version:** 2.0.0  
**Audience:** Compliance, audit, and technical stakeholders  

---

## 1. Introduction and System Overview

### 1.1 Purpose

This Software Design Document (SDD) describes the architecture, data flows, database design, security, and deployment of the **DHL EFRIS Integrator** (also referred to as *Api Document Service*). The system acts as a bridge between DHL billing data and Uganda’s **EFRIS** (Electronic Fiscal Receipting and Invoicing System), providing traceability, auditability, and failure handling for fiscal compliance.

### 1.2 Product Summary

| Attribute | Description |
|-----------|-------------|
| **Product name** | DHL EFRIS Integrator |
| **Artifact name** | DHL-EFRIS-LINK |
| **Version** | 2.0.0 |
| **Deployment** | Windows service via WinSW; HTTP server on port 9992 |

### 1.3 Functional Overview

The system:

- **Ingests** invoice and credit-note data from:
  - **DHL SFTP** (paths for IAS and IBS), synchronising files into a local input directory, and/or
  - **Local file system** (files placed in the configured input folder).
- **Parses** pipe-delimited (`.txt`) billing files and maps content to EFRIS-compliant payloads (T109 invoice, T110 credit note, T108 invoice details, T111 credit-note status, T119 TIN lookup, T121 exchange rate, T144 goods/services).
- **Fiscalizes** by sending requests to a local **EFRIS TCS** (Tax Compliance System) endpoint and processing responses.
- **Persists** successful and failed fiscalization results in **PostgreSQL** for audit and retry.
- **Uploads** success and error JSON results back to **DHL SFTP** (IAS/IBS) and maintains **date-based backup** folders for originals, successes, and failures.
- **Polls** EFRIS for credit-note approval status (T111/T108) on a schedule and uploads approved credit-note results to SFTP.

### 1.4 Document Scope and Audience

This SDD is intended for **compliance and audit** use, with emphasis on:

- **Data flow traceability** from source file to EFRIS and back.
- **Security** and handling of credentials and sensitive data.
- **Failure handling** and correction (retry, status, audit trail).
- **Deployment** as a Windows service using WinSW.

---

## 2. Architecture

### 2.1 High-Level Architecture

The following diagram shows the main components and data flow.

```mermaid
flowchart TB
    subgraph external [External Systems]
        DHL_SFTP[DHL SFTP]
        EFRIS_TCS[EFRIS TCS]
        SMTP[SMTP Mail]
    end

    subgraph app [DHL EFRIS Integrator]
        FilePoller[File Poller]
        Transformer[Transformer]
        FileProcessor[FileProcessor]
        BackgroundTasks[BackgroundTasks]
        WebController[Web Controller]
    end

    subgraph storage [Storage]
        PostgreSQL[(PostgreSQL)]
        InputDir[input]
        OutputDir[output/IAS, output/IBS]
        BackupDir[backup]
        FailedDir[failedinput]
        SysErrDir[syserrors]
    end

    DHL_SFTP -->|Sync .txt| InputDir
    InputDir --> FilePoller
    FilePoller --> Transformer
    Transformer -->|Parse, EFRIS JSON, Fiscalize| FileProcessor
    Transformer --> PostgreSQL
    FileProcessor --> PostgreSQL
    FileProcessor --> OutputDir
    FileProcessor --> BackupDir
    FileProcessor --> DHL_SFTP
    FileProcessor --> FailedDir
    FileProcessor --> SysErrDir
    Transformer --> EFRIS_TCS
    BackgroundTasks --> EFRIS_TCS
    BackgroundTasks --> PostgreSQL
    BackgroundTasks --> DHL_SFTP
    WebController --> EFRIS_TCS
    WebController --> SMTP
```

### 2.2 Deployment and File System Context

Installation root and main directories (all under `C:/Users/Public/dhlefirs` unless overridden):

```mermaid
flowchart LR
    subgraph root [Installation Root]
        input[input]
        output[output]
        backup[backup]
        failedinput[failedinput]
        syserrors[syserrors]
    end

    output --> outputIAS[output/IAS]
    output --> outputIBS[output/IBS]
    backup --> backupIAS[backup/IAS]
    backup --> backupIBS[backup/IBS]
    backupIAS --> origIAS[originals]
    backupIAS --> succIAS[successes]
    backupIAS --> failIAS[failures]
    backupIBS --> origIBS[originals]
    backupIBS --> succIBS[successes]
    backupIBS --> failIBS[failures]
```

- **IAS**: Duty-related flows (remote paths `/out/IAS/work`, `/in/IAS/work`).
- **IBS**: Non-duty flows (remote paths `/out/IBS/work`, `/in/IBS/work`).
- Backup subfolders use date pattern `YYYY_MM_DD` for audit and retention.

### 2.3 Technology Stack

| Layer | Technology |
|-------|------------|
| **Runtime** | Java 8 |
| **Framework** | Spring Boot 2.7.1 |
| **Web** | Spring Web, JSP/JSTL, embedded Tomcat |
| **Data** | Spring Data JPA, PostgreSQL |
| **Integration** | Spring Integration (file, SFTP, mail) |
| **Build** | Maven; executable JAR `DHL-EFRIS-LINK.jar` |
| **Utilities** | Apache POI, EWS, Lombok, Commons IO/Lang3, org.json |

### 2.4 Component Breakdown

| Component | Location | Responsibility |
|-----------|----------|----------------|
| **Entry point** | `DhlefrisApplication` | Bootstrap; create installation folders; start on port 9992 |
| **Constants** | `Constants.java` | Installation path, EFRIS endpoint, company TIN/device/data, file filters |
| **Application config** | `application.properties` | Server port, DB, SFTP, mail, JSP |
| **IntegrationConfig** | `IntegrationConfig` | File poll on `input` (*.txt, 5s) → Transformer → FileProcessor |
| **SftpConfig** | `SftpConfig` | SFTP inbound sync (IAS + IBS) to input dir (10s); outbound gateways IAS/IBS |
| **ParseFile** | `ParseFile` | Parse pipe-delimited file → structured map (invoicetype, tax, line data) |
| **GetJSONString** | `GetJSONString` | Build EFRIS request JSON per interface (T109, T110, T108, T111, T119, T121, T144) |
| **InterfaceCodesRequests** | `InterfaceCodesRequests` | Wrap payload with globalInfo (dataExchangeId, deviceNo, tin, interfaceCode) |
| **InterfaceCodeResponses** | `InterfaceCodeResponses` | Dispatch by interface; call Fiscalize; return decoded map |
| **Fiscalize** | `Fiscalize` | HTTP POST to EFRIS TCS; decode response (incl. Base64/GZIP); return code/message/data |
| **Transformer** | `Transformer` | Orchestrate: duplicate check, parse, T103→T119→T109 or T110, persist T109/T110, move file |
| **FileProcessor** | `FileProcessor` | Handle result: write success/error JSON, upload to SFTP, backup, record failures |
| **BackgroundTasks** | `BackgroundTasks` | Scheduled job: T111 credit-note status → T108; update T110; upload success to SFTP |
| **HomeController** | `HomeController` | `/efris-integrator/`, `/test`, `/checktin/{tin}`, `/testmail` |
| **Repositories** | `repo` package | JPA repositories for T109, T110, line details, invoice_failures |

---

## 3. Database Design

### 3.1 Schema Overview

- **Database:** PostgreSQL (e.g. database name `dhl_efris` from configuration).
- **ORM:** Spring Data JPA with Hibernate; `ddl-auto=update`; dialect `PostgreSQLDialect`.

### 3.2 Tables

| Table | Purpose |
|-------|---------|
| **t109_parsed_invoices** | Successfully fiscalized invoices (T109); one row per internal invoice |
| **t110_parsed_invoices** | Credit notes (T110); reference number, approval status, request/response JSON |
| **t109_parsed_invoice_line_details** | Line-level details for T109 (line number, description, gross amount) |
| **invoice_failures** | Failed fiscalization attempts; reason, request/response, status (e.g. pending/Corrected) |

### 3.3 Table Definitions (Logical)

**t109_parsed_invoices**

- `id` (PK), `internal_invoice_no` (unique), `full_file_name`, `anti_fake_code`, `device_no`, `invoice_id`, `invoice_no`, `invoice_type`, `invoice_kind`, `invoice_industry_code`, `buyer_*`, `gross_amount`, `net_amount`, `tax_amount`, `item_count`, `qr_code`, `issued_date`, `currency`, `internal_invoice_type`, `json_request`, `json_response`, `date_time_added`.

**t110_parsed_invoices**

- `id` (PK), `internal_invoice_no` (unique), `original_internal_invoice_no`, `reference_number`, `approval_status`, `invoice_json_request`, `invoice_json_response`, `credit_note_json_request`, `credit_note_json_response`, `invoice_no`, `anti_fake_code`, `device_no`, `invoice_id`, `invoice_type`, amounts, `qr_code`, `date_time_added`, `date_time_approved`, `currency`, `full_file_name`.

**t109_parsed_invoice_line_details**

- `id` (PK), `internal_invoice_no`, `line_number`, `line_description`, `gross_amount`, `date_time_added`.

**invoice_failures**

- `id` (PK), `internal_invoice_no` (unique), `internal_invoice_type`, `reason_for_failure`, `json_request`, `json_response`, `status`, `date_time_added`, `date_time_corrected`.

### 3.4 Entity Relationship Diagram

```mermaid
erDiagram
    t109_parsed_invoices ||--o{ t109_parsed_invoice_line_details : "has lines"
    t109_parsed_invoices {
        long id PK
        string internal_invoice_no UK
        string full_file_name
        string json_request
        string json_response
        string internal_invoice_type
    }

    t109_parsed_invoice_line_details {
        long id PK
        string internal_invoice_no
        string line_number
        string line_description
        string gross_amount
    }

    t110_parsed_invoices {
        long id PK
        string internal_invoice_no UK
        string original_internal_invoice_no
        string reference_number
        string approval_status
    }

    invoice_failures {
        long id PK
        string internal_invoice_no UK
        string reason_for_failure
        string status
        string json_request
        string json_response
    }

    t109_parsed_invoices ||--o| invoice_failures : "corrected by"
    t110_parsed_invoices }o--|| t109_parsed_invoices : "references original"
```

- **t109_parsed_invoices** and **t109_parsed_invoice_line_details** are linked by `internal_invoice_no`.
- **t110_parsed_invoices** references the original invoice via `original_internal_invoice_no` (logical link to t109).
- **invoice_failures** shares `internal_invoice_no` with T109/T110; when a retry succeeds, status is set to Corrected and `date_time_corrected` is set.

### 3.5 Indexes and Constraints

- **Unique index** on `internal_invoice_no` for:
  - `t109_parsed_invoices`
  - `t110_parsed_invoices`
  - `invoice_failures`
- Identity primary key `id` on all tables.
- No explicit foreign-key constraints in the entity model; relationships are logical for audit and correction tracking.

### 3.6 Compliance and Audit Relevance

- **Traceability:** Each fiscalization is traceable by `internal_invoice_no`, file name, and full `json_request`/`json_response` in the database and in backup folders.
- **Retention:** Backup directories use date-based paths; retention policy should be defined for DB and file system.
- **Failure handling:** Failures stored in `invoice_failures` with reason and status; when a later attempt succeeds, the record is updated to Corrected and `date_time_corrected` is set; related error files may be removed.

---

## 4. Data Flows and Integration

### 4.1 End-to-End Processing Flow

```mermaid
sequenceDiagram
    participant SFTP as DHL SFTP
    participant Input as input folder
    participant Poller as File Poller
    participant Trans as Transformer
    participant Parse as ParseFile
    participant EFRIS as EFRIS TCS
    participant Proc as FileProcessor
    participant DB as PostgreSQL
    participant Out as output/backup
    participant SFTPOut as DHL SFTP

    SFTP->>Input: Sync .txt (IAS/IBS)
    Poller->>Input: Poll every 5s
    Poller->>Trans: File path
    Trans->>Parse: Parse file
    Parse->>Trans: Invoice content map
    Trans->>Trans: T103 / T119 / T109 or T110
    Trans->>EFRIS: POST (Fiscalize)
    EFRIS->>Trans: returnCode, decodedString
    Trans->>DB: Save T109 or T110
    Trans->>Input: Move original to backup/originals
    Trans->>Proc: Result map + file_name
    alt Success
        Proc->>Out: Write _success.json
        Proc->>SFTPOut: Upload success JSON
        Proc->>Out: Move to backup/successes
    else Failure
        Proc->>Out: Write _error.json
        Proc->>DB: Insert/update invoice_failures
        Proc->>SFTPOut: Upload error JSON
        Proc->>Out: Move to backup/failures
    end
```

### 4.2 Credit-Note Approval Flow (BackgroundTasks)

```mermaid
flowchart LR
    A[Query T110 submitted] --> B[T111 EFRIS]
    B --> C{Approved?}
    C -->|Yes| D[T108 get details]
    D --> E[Update T110 Approved]
    E --> F[Write success JSON]
    F --> G[Upload to SFTP]
    C -->|Rejected/Voided| H[Update T110 status]
```

- Runs every 59 seconds for records with `approval_status = 'submitted'`.
- T111 returns approval status; on approval, T108 fetches details, T110 is updated and success JSON is uploaded to SFTP (IAS or IBS per original invoice type).

### 4.3 External Systems

| System | Role | Configuration |
|--------|------|---------------|
| **EFRIS TCS** | Local fiscalization endpoint | URL in Constants (e.g. `http://127.0.0.1:9880/efristcs/ws/tcsapp/getInformation`); company/device/TIN in Constants |
| **DHL SFTP** | Source and destination for billing files and result JSON | application.properties: host, port, user, password, remote IAS/IBS paths; local download dir = input |
| **SMTP** | Email notifications | application.properties: host, port, from; recipients in code (FileProcessor, BackgroundTasks) |

### 4.4 Compliance: Data in Motion and at Rest

- **Sensitive data:** Invoice lines, TINs, buyer/seller details, and fiscal codes are stored in PostgreSQL and in file system backups and are sent to EFRIS TCS and DHL SFTP.
- **Recommendations:**
  - Use **encryption in transit** (SFTP for DHL; HTTPS for EFRIS TCS if available).
  - Restrict **access** to database and installation directory (e.g. service account only).
  - **Credentials:** Do not store production credentials in source; use environment variables or a secure configuration store.

---

## 5. Security and Configuration

### 5.1 Credentials and Secrets

- **Current:** Database, SFTP, and mail settings (and company identifiers) appear in `application.properties` and `Constants.java`.
- **Recommendation:** In production, do not commit credentials. Use environment variables (e.g. `SPRING_DATASOURCE_PASSWORD`), external `application.properties` outside the repo, or a secrets manager. Same for SFTP password and mail credentials.

### 5.2 Network

| Endpoint | Port | Purpose |
|----------|------|---------|
| Application HTTP | 9992 | Web UI, health, `/checktin`, `/testmail` |
| EFRIS TCS | 9880 | Fiscalization API |
| DHL SFTP | 4222 | File transfer |
| SMTP | 25 | Mail |

Document firewall rules and that EFRIS TCS must be reachable from the application host.

### 5.3 File System

- **Installation path:** Single root (e.g. `C:/Users/Public/dhlefirs`). The service account must have read/write access to `input`, `output`, `backup`, `failedinput`, `syserrors`, and any other created subdirectories.
- **Recommendation:** Define and document permissions and avoid sharing this root with unrelated applications.

### 5.4 Audit and Logging

- Fiscalization attempts and failures are recorded in the database and in backup files (request/response JSON).
- **Recommendation:** Use structured logging and a defined log retention policy; consider a dedicated health endpoint that checks DB and EFRIS TCS for monitoring and compliance.

---

## 6. Deployment and Operations (WinSW)

### 6.1 Deployment Model

The application is deployed as a **Windows service** using **WinSW** (Windows Service Wrapper) so that it:

- Starts automatically at system boot.
- Can be restarted on failure (if so configured).
- Runs without an interactive user session.

The runnable artifact is the executable JAR: **DHL-EFRIS-LINK.jar**.

### 6.2 Sample WinSW Configuration

Use a configuration file named to match the service (e.g. `DHL-EFRIS-LINK.xml`). Rename the WinSW executable to the same base name (e.g. `DHL-EFRIS-LINK.exe`) and place it in the same directory as the XML and the JAR.

**Sample: DHL-EFRIS-LINK.xml**

```xml
<service>
  <id>DHL-EFRIS-LINK</id>
  <name>DHL EFRIS Integrator</name>
  <description>DHL EFRIS Integrator – Api Document Service. Bridges DHL billing data to Uganda EFRIS.</description>

  <executable>java</executable>
  <arguments>-jar DHL-EFRIS-LINK.jar</arguments>

  <workingdirectory>C:\Apps\DHL-EFRIS-LINK</workingdirectory>

  <logpath>C:\Apps\DHL-EFRIS-LINK\logs</logpath>
  <log mode="roll-by-time">
    <pattern>yyyyMMdd</pattern>
  </log>

  <startarguments>-Xms256m -Xmx512m</startarguments>
  <stoptimeout>60 sec</stoptimeout>
  <stopparentprocessfirst>true</stopparentprocessfirst>
</service>
```

- **workingdirectory:** Directory that contains `DHL-EFRIS-LINK.jar` and, if used, an external `application.properties`. Must be consistent with `Constants.SystemPathtoInstallation` if that path is relative or if files under it are referenced.
- **executable:** Use full path to `java.exe` if Java is not on the system PATH for the service account (e.g. `C:\Program Files\Java\jdk1.8.0_xxx\bin\java.exe`).
- **arguments:** Add JVM or Spring options if needed (e.g. `-Dspring.config.location=file:./application.properties` or `-Dserver.port=9992`).
- **logpath:** WinSW will create stdout/stderr logs here; ensure the service account has write access.

### 6.3 WinSW Setup Instructions

1. **Prerequisites**
   - Java 8 JRE or JDK installed; `java -jar` works for the service account.
   - PostgreSQL running and database created (e.g. `dhl_efris`).
   - EFRIS TCS running and reachable on the configured URL (e.g. port 9880).
   - Network access to DHL SFTP and SMTP as required.

2. **Installation**
   - Create installation directory (e.g. `C:\Apps\DHL-EFRIS-LINK`).
   - Copy `DHL-EFRIS-LINK.jar` into this directory.
   - Download WinSW (e.g. from https://github.com/winsw/winsw/releases).
   - Rename the WinSW executable to `DHL-EFRIS-LINK.exe` and place it in the same directory.
   - Create `DHL-EFRIS-LINK.xml` as above and adjust `workingdirectory`, `logpath`, and `executable`/`arguments` as needed.
   - Optionally place an external `application.properties` in the working directory and reference it via `-Dspring.config.location`.

3. **Install and start the service**
   - Open an elevated command prompt in the installation directory.
   - Run: `DHL-EFRIS-LINK.exe install`
   - Run: `DHL-EFRIS-LINK.exe start`
   - Verify via Services (services.msc) or: `sc query DHL-EFRIS-LINK`

4. **Stop / Uninstall**
   - Stop: `DHL-EFRIS-LINK.exe stop`
   - Uninstall: `DHL-EFRIS-LINK.exe uninstall`

5. **Dependency order**
   - Start PostgreSQL and EFRIS TCS before starting the DHL EFRIS Integrator service so that health checks and processing can succeed.

### 6.4 Health and Monitoring

- **Basic:** `GET http://localhost:9992/efris-integrator/test` returns a simple “running” message.
- **TIN check:** `GET http://localhost:9992/efris-integrator/checktin/{tin}` exercises EFRIS T119 connectivity.
- **Recommendation:** Implement a dedicated health endpoint (e.g. `/actuator/health` or `/health`) that returns 200/503 and optionally checks DB and EFRIS TCS for compliance and monitoring.

---

## 7. File System Layout

All paths are under the installation root (e.g. `C:/Users/Public/dhlefirs` or the value of `Constants.SystemPathtoInstallation`).

| Path | Purpose | Compliance note |
|------|---------|-----------------|
| `input` | Inbound .txt files (SFTP sync and/or manual drop) | Input retention and access control |
| `output` | Temporary success/error JSON before upload and backup move | — |
| `output/IAS` | Success/error JSON for IAS (duty) | — |
| `output/IBS` | Success/error JSON for IBS | — |
| `backup` | Date-based backup root | Define retention (e.g. by date) |
| `backup/IAS/originals` | Original IAS input files by date (YYYY_MM_DD) | Audit trail of source data |
| `backup/IAS/successes` | Successful IAS result JSON by date | Audit trail of successful fiscalization |
| `backup/IAS/failures` | Failed IAS result JSON by date | Audit trail of failures |
| `backup/IBS/originals` | Original IBS input files by date | As above for IBS |
| `backup/IBS/successes` | Successful IBS result JSON by date | As above |
| `backup/IBS/failures` | Failed IBS result JSON by date | As above |
| `failedinput` | Input files that could not be processed (e.g. validation/move failure) | Review and retention policy |
| `syserrors` | System error output (if used) | Error audit |
| `cnoriginaltxtfilestolearn` | Optional learning/original files for credit notes | If used, define retention |
| `cnoriginalfileslearnedoutputlog` | Optional credit-note learning log output | If used, define retention |

**Naming conventions**

- Backup date subfolders: `YYYY_MM_DD`.
- Success/error files: `{original_filename}_success.json`, `{original_filename}_error.json`.

---

## 8. Compliance and Audit Summary

### 8.1 Data Flow Traceability

- **Source:** File name and `internal_invoice_no` (from parsed content) identify each billing document.
- **Processing:** Each attempt is logged in the database (T109/T110 or invoice_failures) with full request/response JSON where applicable.
- **Backup:** Originals, success JSON, and failure JSON are stored under date-based backup paths for replay and audit.
- **Failures:** Stored in `invoice_failures` with reason and status; when a retry succeeds, status is set to Corrected and `date_time_corrected` is set.

### 8.2 Failure and Correction

- Failed fiscalization creates or updates a row in `invoice_failures` with `reason_for_failure`, `json_request`, `json_response`, and `status` (e.g. pending).
- Successful retry updates the same record to Corrected and sets `date_time_corrected`; related error files may be removed by the application.
- This supports audit of “submitted → failed → corrected” lifecycle.

### 8.3 Recommendations

- **Retention:** Define and document retention periods for the database and for each backup folder.
- **Credentials:** Use external or environment-based configuration for production; no credentials in source control.
- **Integrity:** Consider checksums or integrity checks for critical backup files if required by policy.
- **Approval workflow:** Document the credit-note approval flow (T111 → T108, status updates, SFTP upload) for audit and operational handover.

---

## 9. Appendix

### 9.1 EFRIS Interface Codes (Summary)

| Code | Purpose |
|------|---------|
| T101 | Server time (reference) |
| T103 | Server/time or validation (used in flow) |
| T108 | Get invoice details (e.g. by invoice number) |
| T109 | Submit invoice (fiscalize) |
| T110 | Submit credit note |
| T111 | Query credit-note approval status |
| T119 | Query taxpayer information by TIN |
| T121 | Exchange rate (e.g. for currency) |
| T144 | Goods/services configuration (measure unit, etc.) |

### 9.2 Glossary

| Term | Meaning |
|------|---------|
| **EFRIS** | Electronic Fiscal Receipting and Invoicing System (Uganda) |
| **TCS** | Tax Compliance System (local EFRIS endpoint) |
| **IAS** | DHL path set for duty-related flows |
| **IBS** | DHL path set for non-duty flows |
| **Fiscalize** | Submit document to EFRIS and receive fiscal response (e.g. invoice number, QR) |
| **internal_invoice_no** | Internal identifier for the invoice/credit (e.g. DHL invoice number from file) |

---

*End of Software Design Document*
