# Proposal: Cloud Migration and GUI Upgrade  
## DHL EFRIS Integrator

**Document version:** 1.0  
**Date:** March 2025  
**Prepared for:** DHL International (U) Ltd  
**Total investment:** UGX 20,460,000 (inclusive)  

---

## 1. Executive Summary

The DHL EFRIS Integrator currently runs on a **physical on-premises computer** and is operated with **no dedicated graphical interface**. Monitoring, troubleshooting, and control depend on direct access to the machine and manual checks. Moving the system to a **cloud-hosted VM** improves availability and removes dependency on a single physical device but also removes the option of “walking up to the machine” to monitor or intervene. Without a proper **monitoring and control GUI**, the person responsible for the system would need to log into the VM repeatedly, run commands, and inspect logs and databases manually—**increasing** workload and delay instead of reducing it.

This proposal recommends:

1. **Migrating** the existing DHL EFRIS Integrator to a **cloud VM** with minimal change to current behaviour (same application, same WinSW/service model if applicable, or equivalent service setup on the VM).
2. **Adding a web-based GUI** to provide monitoring, application control (start/stop, pause fiscalization), reports, invoice search, and email alerts for failed invoices—so that one operator can manage the system efficiently from anywhere, with less manual effort and faster response to issues.

The **total cost** for migration plus GUI upgrade is **UGX 20,460,000**, as detailed in Section 6.

---

## 2. Current State and Challenges

### 2.1 How the System Runs Today

- **Deployment:** Physical computer on premises; application runs as a **Windows service** via WinSW.
- **Access:** Operator can physically access the machine to check the service, view folders (input/output/backup/failed), and inspect the database or logs.
- **Limited web interface:** Only basic endpoints exist (e.g. “Efris Integrator Running!”, TIN check, test mail). There is **no dashboard**, **no start/stop control**, **no pause**, **no reports**, and **no structured email alerts** for failures.
- **Monitoring:** Relies on the responsible person periodically checking the machine, folder contents, and database (e.g. `invoice_failures`) to see if anything has failed or is stuck.

### 2.2 Pain Points

| Pain point | Impact |
|------------|--------|
| No single view of system health | Operator must open multiple tools (service manager, DB, folders) to understand status. |
| No remote control | Start/stop or “pause processing” requires RDP or physical access to the machine. |
| No built-in reports | Counts, success/failure rates, and trends require manual DB queries or Excel. |
| No invoice lookup | Finding an invoice or its EFRIS details means querying the database directly. |
| No proactive error alerts | Failed invoices are only discovered when someone checks the system; no automatic email. |
| Dependency on one physical box | Hardware failure or power issues take the whole system offline. |

---

## 3. Why Move to the Cloud?

- **Availability:** Cloud VMs typically have better power, cooling, and redundancy than a single on-site PC.
- **Access:** The system can be reached over the network from authorised users without being tied to one office or machine.
- **Backup and recovery:** VM snapshots and cloud backups support faster recovery than ad hoc backups on a physical PC.
- **Scalability:** If more CPU/RAM or disk is needed later, the VM can be resized without replacing hardware.

**Important:** Moving to the cloud **by itself** does not reduce operator workload. Once the application is on a VM, there is **no physical access**. All monitoring and control must be done remotely. Without a proper GUI, the operator would have to:

- Log into the VM (e.g. RDP) frequently.
- Run commands or open tools to check service status, folders, and database.
- Manually identify failures and decide when to pause or restart.

This would **increase** time spent on routine checks and still leave room for delayed detection of errors. **The GUI upgrade is what turns the cloud move into a workload reduction and better control.**

---

## 4. Why the GUI Upgrade Is Necessary (Especially in the Cloud)

### 4.1 Cloud Changes the Way the System Is Operated

| Before (physical) | After (cloud, without GUI) | After (cloud, with GUI) |
|-------------------|----------------------------|--------------------------|
| Operator can look at the machine and folder windows | Operator must RDP into VM and open multiple tools | Operator opens one web dashboard from any browser |
| Start/stop via Services console on the PC | Same, but only via RDP to VM | Start/stop (and pause) from the web UI |
| Check failures by opening DB or folders | Same, but only after connecting to VM | Failures visible on dashboard; email alerts when errors occur |
| “Is it running?” = look at the machine or service | “Is it running?” = connect to VM and check | “Is it running?” = look at dashboard or receive alerts |

Without a GUI, the cloud VM would force the operator to **remote in** for every check and action. With a GUI, the operator can **monitor and control the application from anywhere**, with less time spent on repetitive checks and faster response to failures.

### 4.2 Reducing Workload for the Person Who Monitors It

Today, monitoring is **reactive and manual**:

- Periodically check that the service is running.
- Periodically check input/output/backup/failed folders and database for errors.
- Manually identify which invoices failed and why.
- Manually decide when to pause (e.g. during maintenance) or restart.

The proposed GUI is designed to **reduce this workload** by:

1. **Single dashboard** – One place to see application status, recent activity, and failure counts instead of opening several tools.
2. **Start/stop and pause** – Control the application and the fiscalization “pick and process” loop from the UI, without RDP or command line.
3. **Reports** – Pre-built reports (e.g. daily/weekly success vs failure, volumes) so the operator does not have to write SQL or export data to Excel.
4. **Invoice search** – Find an invoice by number (or other key) and see its details from the database in the UI, instead of running DB queries.
5. **Email alerts** – Automatic emails when invoices fail fiscalization, so the operator is notified immediately and does not have to poll the system.

Together, these changes allow **one person** to monitor and operate the system with **less time spent on routine checks** and **faster response to errors**, which is especially important when the system is in the cloud and not physically visible.

---

## 5. Scope of Work

### 5.1 Part A: Migration to Cloud VM

- Provision a **cloud VM** (e.g. Windows Server) with sufficient CPU, RAM, and disk for the existing application and PostgreSQL (or equivalent if DB is on the same/different VM).
- Install and configure the **DHL EFRIS Integrator** (existing JAR and configuration) so it runs in the same way as today (e.g. as a Windows service via WinSW, or equivalent service mechanism on the VM).
- Ensure **network connectivity** from the VM to:
  - DHL SFTP (IAS/IBS).
  - EFRIS TCS (if TCS remains on-premises, via VPN or secure link; or TCS may be co-hosted / reachable from cloud per your architecture).
  - SMTP for outgoing mail.
- **No change** to core fiscalization logic; only hosting and environment change.
- Basic **handover**: document VM details, access, and how to start/stop the service until the new GUI is in place.

### 5.2 Part B: Web-Based Monitoring and Control GUI

The following functionality will be added and exposed through a **web-based GUI** (integrated into the existing application or a dedicated module, accessible on the same port or a defined path, with appropriate access control).

| # | Feature | Description |
|---|---------|-------------|
| 1 | **Application monitoring dashboard** | Single screen showing: service/application status (running/stopped), recent processing activity (e.g. last files processed, counts), and high-level success/failure indicators (e.g. from `invoice_failures` and parsed tables). |
| 2 | **Start and stop application** | Buttons (or equivalent) in the GUI to start and stop the application (e.g. Windows service or process). Actions are restricted to authorised users. |
| 3 | **Pause fiscalization** | A control to **pause** the function that picks files from the input folder and processes them (e.g. disable or stop the file poller). When paused, no new files are taken from input; when resumed, processing continues. Useful for maintenance or troubleshooting. |
| 4 | **Reports** | Pre-defined reports available from the GUI, e.g.: volume of invoices processed (by day/week), success vs failure counts, list of failed invoices (from `invoice_failures`) with reason and date. Export (e.g. CSV/Excel) where useful. |
| 5 | **Invoice search and details** | Search by invoice number (or internal invoice number / reference) and display details from the database (e.g. from `t109_parsed_invoices`, `t110_parsed_invoices`, and related line details or `invoice_failures`). One screen per invoice with key fields and, where applicable, request/response summary. |
| 6 | **Email alerts for invoices with errors** | When an invoice fails fiscalization (record written to `invoice_failures`), the system sends an **email alert** to a configurable list of recipients (e.g. the operator and relevant team). Alert to include at least: internal invoice number, reason for failure, and optionally a link or reference to the GUI for that invoice. |

### 5.3 Out of Scope (Unless Agreed Otherwise)

- Changes to EFRIS TCS or DHL SFTP interfaces.
- Changes to the core parsing or fiscalization logic (except where required to support pause or to trigger alerts).
- Mobile-native app; the GUI will be web-based and usable on mobile browsers if needed.
- Custom integrations (e.g. ticketing systems) unless specified in a separate change order.

---

## 6. Investment Summary (Total: UGX 20,460,000)

All figures are in **Uganda Shillings (UGX)** and are inclusive of labour, design, implementation, and internal coordination. Any third-party costs (e.g. cloud subscription, licenses) are excluded unless explicitly stated.

| # | Item | Description | Amount (UGX) |
|---|------|-------------|--------------|
| 1 | **Cloud migration** | VM provisioning, installation of application and dependencies (e.g. Java, PostgreSQL if applicable), WinSW/service setup, network and firewall configuration, connectivity to SFTP/EFRIS/SMTP, basic handover documentation. | 3,460,000 |
| 2 | **Monitoring dashboard** | Design and build of the main monitoring screen: application status, recent activity, success/failure summary, and integration with existing data sources. | 4,000,000 |
| 3 | **Application control (start/stop and pause)** | Implementation of start/stop for the application (service) and pause/resume for the fiscalization input-processing loop; secure API and GUI controls; basic audit (who did what, when). | 3,500,000 |
| 4 | **Reports** | Design and implementation of predefined reports (e.g. processing volumes, success/failure counts, failed-invoice list) with export (e.g. CSV/Excel) and integration with the GUI. | 3,500,000 |
| 5 | **Invoice search and details** | Search screen and detail view for invoices using data from `t109_parsed_invoices`, `t110_parsed_invoices`, and related tables; display of key fields and, where relevant, failure reason from `invoice_failures`. | 2,500,000 |
| 6 | **Email alerts for failed invoices** | Trigger on new `invoice_failures` record; configurable recipient list; email content with invoice reference and failure reason; optional link/reference to GUI; testing and documentation. | 2,000,000 |
| 7 | **Testing, documentation and handover** | End-to-end testing (migration + GUI), user-oriented documentation (how to use the dashboard, controls, reports, search, and alerts), operator handover, and a short warranty/support period for defect fixes. | 1,500,000 |
|   | **Total** | | **20,460,000** |

Payment terms and schedule (e.g. milestone-based) can be agreed in the contract.

---

## 7. High-Level Timeline (Indicative)

| Phase | Activities | Duration (indicative) |
|-------|------------|------------------------|
| **Phase 1: Cloud migration** | VM setup, install app and DB, network/EFRIS/SFTP/mail config, smoke test, handover of “as-is” running system. | 1–2 weeks |
| **Phase 2: GUI and controls** | Dashboard, start/stop, pause fiscalization, invoice search and details. | 2–3 weeks |
| **Phase 3: Reports and alerts** | Reports (volumes, failures), email alerts for failed invoices, configuration and testing. | 1–2 weeks |
| **Phase 4: Testing and handover** | UAT, documentation, operator training, go-live and short support period. | 1 week |

**Total estimated duration:** approximately 5–8 weeks from kick-off, depending on access to environments, EFRIS TCS connectivity, and UAT availability.

---

## 8. Benefits Summary

| Benefit | How it is achieved |
|---------|---------------------|
| **Less manual monitoring** | One dashboard instead of multiple tools; email alerts instead of periodic manual checks. |
| **Faster response to failures** | Alerts when invoices fail; operator can search and view details in the GUI without DB access. |
| **Remote control** | Start/stop and pause from the browser; no need to RDP into the VM for routine control. |
| **Better visibility** | Reports for management and audit; clear view of success/failure and volumes. |
| **Higher availability** | Cloud VM reduces dependency on a single physical PC and supports backup/recovery. |
| **Easier handover** | One person can run the system using the GUI; documentation supports training and continuity. |

---

## 9. Risks and Assumptions

- **EFRIS TCS connectivity:** Migration assumes that the EFRIS TCS endpoint is reachable from the cloud VM (e.g. via VPN or if TCS is moved/hosted in a way that allows cloud access). If TCS must stay on-premises, a secure link (e.g. site-to-site VPN) is assumed to be in place.
- **Access control:** The GUI will be protected (e.g. login and role-based access) so that only authorised users can start/stop, pause, or view sensitive data. Exact roles (e.g. viewer vs operator vs admin) can be defined during design.
- **Browser support:** The GUI will target modern browsers (e.g. Chrome, Edge, Firefox); legacy browsers are out of scope unless agreed.

---

## 10. Next Steps (Step 2)

1. **Acceptance of this proposal** – Sign-off on scope, cost (UGX 20,460,000), and high-level timeline.
2. **Kick-off and detailed design** – Confirm VM and network details, EFRIS TCS connectivity, and GUI wireframes or user stories for dashboard, control, reports, search, and alerts.
3. **Build and test** – Execute migration (Phase 1), then implement GUI and alerts (Phases 2–3), with testing and UAT.
4. **Go-live and handover** – Cut-over to cloud, enable GUI and alerts, train operator, hand over documentation, and start short support period.

Upon acceptance, work will proceed as outlined above; any change in scope will be documented and may affect cost and timeline.

---

*End of proposal.*
