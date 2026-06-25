const API_BASE = import.meta.env.VITE_API_BASE_URL || "";

async function parseResponse(response) {
  const contentType = response.headers.get("content-type") || "";
  const data = contentType.includes("application/json")
    ? await response.json()
    : await response.text();

  if (!response.ok) {
    const message =
      typeof data === "object" && data?.message
        ? data.message
        : "Request failed";
    throw new Error(message);
  }

  return data;
}

export async function submitTransaction(payload) {
  const response = await fetch(`${API_BASE}/api/v1/transactions`, {
    method: "POST",
    headers: {
      "Content-Type": "application/json"
    },
    body: JSON.stringify(payload)
  });

  return parseResponse(response);
}

export async function fetchTransactionStatus(transactionId) {
  const response = await fetch(
    `${API_BASE}/api/v1/transactions/status/${encodeURIComponent(transactionId)}`
  );

  return parseResponse(response);
}

export async function fetchAuditLogs() {
  const response = await fetch(`${API_BASE}/api/v1/transactions/audit-logs`);
  return parseResponse(response);
}

export async function fetchAuditLog(transactionId) {
  const response = await fetch(
    `${API_BASE}/api/v1/transactions/audit-logs/${encodeURIComponent(transactionId)}`
  );

  return parseResponse(response);
}

export async function fetchDashboardOverview() {
  const response = await fetch(`${API_BASE}/api/v1/dashboard/overview`);
  return parseResponse(response);
}
