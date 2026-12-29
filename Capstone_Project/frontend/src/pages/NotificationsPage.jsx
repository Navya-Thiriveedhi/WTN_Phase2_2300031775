import React, { useEffect, useState } from "react";
import { apiRequest } from "../api.js";
import { IconBell } from "../components/Icons.jsx";

export default function NotificationsPage({ user }) {
  const [items, setItems] = useState([]);
  const [error, setError] = useState("");
  const isStaff = user.role === "FACULTY" || user.role === "ADMIN";

  async function load() {
    try {
      const path = isStaff ? "/api/notifications" : "/api/notifications/my";
      setItems(await apiRequest(path));
    } catch (err) {
      setError(err.message);
    }
  }

  useEffect(() => {
    load();
    // eslint-disable-next-line react-hooks/exhaustive-deps
  }, []);

  return (
    <div>
      <div className="d-flex flex-wrap justify-content-between align-items-center gap-2 mb-4">
        <div>
          <h4 className="fw-bold mb-1">Notifications</h4>
          <p className="text-muted small mb-0">Real-time updates generated when examinations are submitted or graded.</p>
        </div>
        <button className="btn btn-light border btn-sm px-3" onClick={load}>Refresh</button>
      </div>
      {error && <div className="alert alert-danger py-2 small rounded-3">{error}</div>}

      <div className="ep-card overflow-hidden">
        {items.map((n, idx) => (
          <div
            className={`p-3 d-flex align-items-start gap-3 ${idx < items.length - 1 ? "border-bottom" : ""}`}
            key={n.id}
          >
            <div className="ep-icon-box ep-icon-indigo" style={{ width: 38, height: 38 }}>
              <IconBell size={17} />
            </div>
            <div className="flex-grow-1">
              <div className="d-flex flex-wrap justify-content-between align-items-center gap-2 mb-1">
                <strong className="small">{n.title}</strong>
                <span className="ep-badge ep-badge-slate">{n.createdAt?.replace("T", " ").slice(0, 19)}</span>
              </div>
              <p className="mb-0 small text-muted">{n.message}</p>
            </div>
          </div>
        ))}
        {items.length === 0 && (
          <div className="text-center py-5 text-muted small">
            No notifications yet.
          </div>
        )}
      </div>
    </div>
  );
}
