import { useEffect, useState } from "react";
import {
  fetchDashboardOverview,
  fetchAuditLog,
  fetchAuditLogs,
  fetchTransactionStatus,
  submitTransaction
} from "./api";

const initialForm = {
  transactionId: "",
  userId: "",
  amount: "",
  location: "India",
  channel: "web",
  deviceId: ""
};

function StatusBadge({ value }) {
  const variant =
    value === "PROCESSED"
      ? "success"
      : value === "FAILED"
        ? "danger"
        : value === "QUEUED"
          ? "warning text-dark"
          : "secondary";

  return <span className={`badge rounded-pill bg-${variant}`}>{value}</span>;
}

function DecisionBadge({ value }) {
  const variant =
    value === "BLOCK"
      ? "danger"
      : value === "STEP_UP"
        ? "warning text-dark"
        : value === "ALLOW"
          ? "success"
          : "secondary";

  return <span className={`badge rounded-pill bg-${variant}`}>{value || "N/A"}</span>;
}

export default function App() {
  const [form, setForm] = useState(initialForm);
  const [overview, setOverview] = useState(null);
  const [submitResult, setSubmitResult] = useState(null);
  const [statusId, setStatusId] = useState("");
  const [statusResult, setStatusResult] = useState(null);
  const [auditId, setAuditId] = useState("");
  const [selectedAudit, setSelectedAudit] = useState(null);
  const [auditLogs, setAuditLogs] = useState([]);
  const [loadingLogs, setLoadingLogs] = useState(true);
  const [error, setError] = useState("");
  const [busy, setBusy] = useState("");

  useEffect(() => {
    loadOverview();
    loadAuditLogs();
  }, []);

  async function loadOverview() {
    try {
      const response = await fetchDashboardOverview();
      setOverview(response);
    } catch (fetchError) {
      setError(fetchError.message);
    }
  }

  async function loadAuditLogs() {
    setLoadingLogs(true);
    try {
      const logs = await fetchAuditLogs();
      setAuditLogs(logs);
    } catch (fetchError) {
      setError(fetchError.message);
    } finally {
      setLoadingLogs(false);
    }
  }

  function updateForm(event) {
    const { name, value } = event.target;
    setForm((current) => ({ ...current, [name]: value }));
  }

  async function handleSubmit(event) {
    event.preventDefault();
    setBusy("submit");
    setError("");
    setSubmitResult(null);

    try {
      const payload = {
        ...form,
        amount: Number(form.amount)
      };
      const response = await submitTransaction(payload);
      setSubmitResult(response);
      setStatusId(response.transactionId);
      setForm(initialForm);
      await Promise.all([loadOverview(), loadAuditLogs()]);
    } catch (submitError) {
      setError(submitError.message);
    } finally {
      setBusy("");
    }
  }

  async function handleStatusLookup(event) {
    event.preventDefault();
    if (!statusId.trim()) {
      return;
    }

    setBusy("status");
    setError("");
    try {
      const response = await fetchTransactionStatus(statusId.trim());
      setStatusResult(response);
    } catch (statusError) {
      setStatusResult(null);
      setError(statusError.message);
    } finally {
      setBusy("");
    }
  }

  async function handleAuditLookup(event) {
    event.preventDefault();
    if (!auditId.trim()) {
      return;
    }

    setBusy("audit");
    setError("");
    try {
      const response = await fetchAuditLog(auditId.trim());
      setSelectedAudit(response);
    } catch (auditError) {
      setSelectedAudit(null);
      setError(auditError.message);
    } finally {
      setBusy("");
    }
  }

  return (
    <div className="app-shell">
      <div className="container py-4 py-lg-5">
        <section className="hero-card mb-4 mb-lg-5">
          <div className="hero-orb hero-orb-one" />
          <div className="hero-orb hero-orb-two" />
          <div className="row g-4 align-items-center position-relative">
            <div className="col-xl-7">
{/*               <p className="eyebrow mb-2">Major Project Submission Dashboard</p> */}
              <h1 className="display-5 fw-bold mb-3">
                Hybrid fraud detection system with rule scoring, behavioral checks, and audit-ready persistence
              </h1>
              <p className="hero-copy mb-4">
                This interface demonstrates the complete academic project flow: transaction intake,
                asynchronous risk processing, fraud decisioning, and PostgreSQL audit tracking.
              </p>
              <div className="hero-pills">
                <span>Real-time transaction screening</span>
                <span>Rule + heuristic scoring</span>
                <span>Case-ready audit trail</span>
              </div>
            </div>
            <div className="col-xl-5">
              <div className="stats-grid">
                <div className="stat-tile">
                  <span className="stat-label">Total Audits</span>
                  <strong>{overview?.totalAudits ?? 0}</strong>
                </div>
                <div className="stat-tile">
                  <span className="stat-label">Allow</span>
                  <strong>{overview?.allowCount ?? 0}</strong>
                </div>
                <div className="stat-tile">
                  <span className="stat-label">Step-Up</span>
                  <strong>{overview?.stepUpCount ?? 0}</strong>
                </div>
                <div className="stat-tile">
                  <span className="stat-label">Blocked</span>
                  <strong>{overview?.blockCount ?? 0}</strong>
                </div>
              </div>
            </div>
          </div>
        </section>

        {error ? (
          <div className="alert alert-danger shadow-sm" role="alert">
            {error}
          </div>
        ) : null}

        <div className="row g-4 mb-4">
          <div className="col-lg-4">
            <div className="card border-0 shadow-sm h-100 info-card">
              <div className="card-body p-4">
                <p className="section-kicker">Project Overview</p>
                <h2 className="h4 mb-3">{overview?.projectName ?? "Fraud Detection System"}</h2>
                <p className="text-secondary mb-4">
                  {overview?.projectTagline ??
                    "Hybrid fraud analysis with transaction scoring and audit logging."}
                </p>
                <ul className="mini-list">
                  <li>Backend: {overview?.stack?.backend ?? "Spring Boot 3 + Java 21"}</li>
                  <li>Frontend: {overview?.stack?.frontend ?? "React + Vite + Bootstrap"}</li>
                  <li>Database: {overview?.stack?.database ?? "PostgreSQL"}</li>
                  <li>Cache: {overview?.stack?.cache ?? "Redis"}</li>
                  <li>Stream Layer: {overview?.stack?.stream ?? "Kafka"}</li>
                </ul>
              </div>
            </div>
          </div>

          <div className="col-lg-4">
            <div className="card border-0 shadow-sm h-100 info-card">
              <div className="card-body p-4">
                <p className="section-kicker">Decision Thresholds</p>
                <h2 className="h4 mb-3">Risk Score Policy</h2>
                <div className="threshold-stack">
                  <div className="threshold-row">
                    <span>0 - {overview?.thresholds?.allowMax ?? 39}</span>
                    <strong className="text-success">ALLOW</strong>
                  </div>
                  <div className="threshold-row">
                    <span>40 - {overview?.thresholds?.stepUpMax ?? 74}</span>
                    <strong className="text-warning">STEP-UP AUTH</strong>
                  </div>
                  <div className="threshold-row">
                    <span>{overview?.thresholds?.blockMin ?? 75} - 100</span>
                    <strong className="text-danger">BLOCK</strong>
                  </div>
                </div>
                <p className="small text-secondary mb-0">
                  High-value transactions above {overview?.thresholds?.highAmount ?? 50000} and
                  rapid user velocity above {overview?.thresholds?.velocityLimit ?? 3} increase risk.
                </p>
              </div>
            </div>
          </div>

          <div className="col-lg-4">
            <div className="card border-0 shadow-sm h-100 info-card">
              <div className="card-body p-4">
                <p className="section-kicker">System Modules</p>
                <h2 className="h4 mb-3">Submission-Ready Scope</h2>
                <ul className="mini-list">
                  <li>Transaction ingestion and duplicate protection</li>
                  <li>Rule engine for amount, device, location, and channel checks</li>
                  <li>Behavioral profiling with Redis-backed recent activity</li>
                  <li>Queue-based asynchronous processing through Kafka</li>
                  <li>Audit log persistence and status retrieval APIs</li>
                </ul>
              </div>
            </div>
          </div>
        </div>

        <div className="row g-4">
          <div className="col-xl-5">
            <div className="card border-0 shadow-sm h-100">
              <div className="card-body p-4">
                <h2 className="h4 mb-3">Submit Transaction</h2>
                <p className="text-secondary mb-4">
                  Use this form to send a transaction into the fraud analysis pipeline.
                </p>
                <form onSubmit={handleSubmit} className="row g-3">
                  <div className="col-md-6">
                    <label className="form-label">Transaction ID</label>
                    <input
                      className="form-control"
                      name="transactionId"
                      value={form.transactionId}
                      onChange={updateForm}
                      placeholder="TXN-1001"
                      required
                    />
                  </div>
                  <div className="col-md-6">
                    <label className="form-label">User ID</label>
                    <input
                      className="form-control"
                      name="userId"
                      value={form.userId}
                      onChange={updateForm}
                      placeholder="USER-01"
                      required
                    />
                  </div>
                  <div className="col-md-6">
                    <label className="form-label">Amount</label>
                    <input
                      className="form-control"
                      name="amount"
                      type="number"
                      min="1"
                      value={form.amount}
                      onChange={updateForm}
                      placeholder="62000"
                      required
                    />
                  </div>
                  <div className="col-md-6">
                    <label className="form-label">Location</label>
                    <input
                      className="form-control"
                      name="location"
                      value={form.location}
                      onChange={updateForm}
                      required
                    />
                  </div>
                  <div className="col-md-6">
                    <label className="form-label">Channel</label>
                    <select
                      className="form-select"
                      name="channel"
                      value={form.channel}
                      onChange={updateForm}
                    >
                      <option value="web">web</option>
                      <option value="mobile">mobile</option>
                      <option value="batch">batch</option>
                    </select>
                  </div>
                  <div className="col-md-6">
                    <label className="form-label">Device ID</label>
                    <input
                      className="form-control"
                      name="deviceId"
                      value={form.deviceId}
                      onChange={updateForm}
                      placeholder="temp123"
                      required
                    />
                  </div>
                  <div className="col-12 d-grid">
                    <button
                      className="btn btn-primary btn-lg"
                      type="submit"
                      disabled={busy === "submit"}
                    >
                      {busy === "submit" ? "Submitting..." : "Queue Transaction"}
                    </button>
                  </div>
                </form>

                {submitResult ? (
                  <div className="result-card mt-4">
                    <h3 className="h6 mb-3">Queue Acknowledgement</h3>
                    <p className="mb-2">
                      <strong>Transaction:</strong> {submitResult.transactionId}
                    </p>
                    <p className="mb-2">
                      <strong>Status:</strong> <StatusBadge value={submitResult.status} />
                    </p>
                    <p className="mb-0 text-secondary">{submitResult.message}</p>
                  </div>
                ) : null}
              </div>
            </div>
          </div>

          <div className="col-xl-7">
            <div className="row g-4">
              <div className="col-12">
                <div className="card border-0 shadow-sm">
                  <div className="card-body p-4">
                    <h2 className="h4 mb-3">Track Transaction Status</h2>
                    <p className="text-secondary mb-4">
                      Retrieve the latest queue state and fraud decision for a submitted transaction.
                    </p>
                    <form className="row g-3" onSubmit={handleStatusLookup}>
                      <div className="col-md-8">
                        <input
                          className="form-control"
                          value={statusId}
                          onChange={(event) => setStatusId(event.target.value)}
                          placeholder="Enter transaction ID"
                        />
                      </div>
                      <div className="col-md-4 d-grid">
                        <button className="btn btn-outline-primary" disabled={busy === "status"}>
                          {busy === "status" ? "Checking..." : "Check Status"}
                        </button>
                      </div>
                    </form>

                    {statusResult ? (
                      <div className="row g-3 mt-2">
                        <div className="col-md-4">
                          <div className="result-card h-100">
                            <div className="small text-secondary mb-1">Pipeline Status</div>
                            <StatusBadge value={statusResult.status} />
                          </div>
                        </div>
                        <div className="col-md-4">
                          <div className="result-card h-100">
                            <div className="small text-secondary mb-1">Decision</div>
                            <DecisionBadge value={statusResult.decision} />
                          </div>
                        </div>
                        <div className="col-md-4">
                          <div className="result-card h-100">
                            <div className="small text-secondary mb-1">Score</div>
                            <strong>{statusResult.score ?? "Pending"}</strong>
                          </div>
                        </div>
                        <div className="col-12">
                          <div className="result-card">
                            <div className="small text-secondary mb-2">Triggered Rules</div>
                            {statusResult.triggeredRules?.length ? (
                              <ul className="mb-0">
                                {statusResult.triggeredRules.map((rule) => (
                                  <li key={rule}>{rule}</li>
                                ))}
                              </ul>
                            ) : (
                              <p className="mb-0 text-secondary">No triggered rules yet.</p>
                            )}
                          </div>
                        </div>
                      </div>
                    ) : null}
                  </div>
                </div>
              </div>

              <div className="col-12">
                <div className="card border-0 shadow-sm">
                  <div className="card-body p-4">
                    <div className="d-flex justify-content-between align-items-center mb-3 flex-wrap gap-2">
                      <h2 className="h4 mb-0">Recent Audit Logs</h2>
                      <button
                        className="btn btn-sm btn-outline-secondary"
                        type="button"
                        onClick={() => {
                          loadOverview();
                          loadAuditLogs();
                        }}
                      >
                        Refresh
                      </button>
                    </div>

                    {loadingLogs ? (
                      <p className="text-secondary mb-0">Loading audit logs...</p>
                    ) : (
                      <div className="table-responsive">
                        <table className="table table-hover align-middle mb-0">
                          <thead>
                            <tr>
                              <th>Transaction</th>
                              <th>Channel</th>
                              <th>Decision</th>
                              <th>Score</th>
                            </tr>
                          </thead>
                          <tbody>
                            {auditLogs.length ? (
                              auditLogs.map((log) => (
                                <tr key={log.transactionId}>
                                  <td>{log.transactionId}</td>
                                  <td>{log.channel}</td>
                                  <td><DecisionBadge value={log.decision} /></td>
                                  <td>{log.score}</td>
                                </tr>
                              ))
                            ) : (
                              <tr>
                                <td colSpan="4" className="text-secondary">
                                  No audit logs found yet.
                                </td>
                              </tr>
                            )}
                          </tbody>
                        </table>
                      </div>
                    )}
                  </div>
                </div>
              </div>

              <div className="col-12">
                <div className="card border-0 shadow-sm">
                  <div className="card-body p-4">
                    <h2 className="h4 mb-3">Find Audit By Transaction ID</h2>
                    <p className="text-secondary mb-4">
                      Search the persisted PostgreSQL audit trail for a specific transaction record.
                    </p>
                    <form className="row g-3" onSubmit={handleAuditLookup}>
                      <div className="col-md-8">
                        <input
                          className="form-control"
                          value={auditId}
                          onChange={(event) => setAuditId(event.target.value)}
                          placeholder="Enter transaction ID"
                        />
                      </div>
                      <div className="col-md-4 d-grid">
                        <button className="btn btn-outline-dark" disabled={busy === "audit"}>
                          {busy === "audit" ? "Searching..." : "Find Audit"}
                        </button>
                      </div>
                    </form>

                    {selectedAudit ? (
                      <div className="result-card mt-3">
                        <div className="row g-3">
                          <div className="col-md-6">
                            <div><strong>Transaction ID:</strong> {selectedAudit.transactionId}</div>
                            <div><strong>User ID:</strong> {selectedAudit.userId}</div>
                            <div><strong>Location:</strong> {selectedAudit.location}</div>
                          </div>
                          <div className="col-md-6">
                            <div><strong>Channel:</strong> {selectedAudit.channel}</div>
                            <div><strong>Decision:</strong> <DecisionBadge value={selectedAudit.decision} /></div>
                            <div><strong>Score:</strong> {selectedAudit.score}</div>
                          </div>
                        </div>
                      </div>
                    ) : null}
                  </div>
                </div>
              </div>
            </div>
          </div>
        </div>

        <section className="architecture-panel mt-4 mt-lg-5">
          <div className="row g-4">
            <div className="col-md-3">
              <div className="architecture-step">
                <span className="architecture-index">01</span>
                <h3>Input Layer</h3>
                <p>REST API receives transaction payloads from web or mobile channels.</p>
              </div>
            </div>
            <div className="col-md-3">
              <div className="architecture-step">
                <span className="architecture-index">02</span>
                <h3>Processing Queue</h3>
                <p>Kafka decouples ingestion from fraud scoring for asynchronous analysis.</p>
              </div>
            </div>
            <div className="col-md-3">
              <div className="architecture-step">
                <span className="architecture-index">03</span>
                <h3>Risk Engine</h3>
                <p>Rules and Redis-backed behavior signals produce a combined fraud score.</p>
              </div>
            </div>
            <div className="col-md-3">
              <div className="architecture-step">
                <span className="architecture-index">04</span>
                <h3>Audit Storage</h3>
                <p>PostgreSQL stores the final decision, score, and triggered rules.</p>
              </div>
            </div>
          </div>
        </section>
      </div>
    </div>
  );
}
