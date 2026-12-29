import React, { useState } from "react";
import { apiRequest, saveAuth } from "../api.js";
import { IconLogo, IconShield, IconClock, IconChart } from "../components/Icons.jsx";

export default function LoginPage({ onLogin }) {
  const [isRegister, setIsRegister] = useState(false);
  const [fullName, setFullName] = useState("");
  const [email, setEmail] = useState("");
  const [password, setPassword] = useState("");
  const [role, setRole] = useState("STUDENT");
  const [error, setError] = useState("");
  const [loading, setLoading] = useState(false);

  async function handleSubmit(e) {
    e.preventDefault();
    setError("");
    setLoading(true);
    try {
      const path = isRegister ? "/api/auth/register" : "/api/auth/login";
      const body = isRegister
        ? { fullName, email, password, role }
        : { email, password };
      const data = await apiRequest(path, {
        method: "POST",
        body: JSON.stringify(body)
      });
      saveAuth(data);
      onLogin(data);
    } catch (err) {
      setError(err.message);
    } finally {
      setLoading(false);
    }
  }

  return (
    <div className="ep-auth-wrapper">
      {/* Left Hero Panel */}
      <div className="ep-auth-hero">
        <div className="d-flex align-items-center gap-2">
          <div className="ep-brand-mark">
            <IconLogo size={20} />
          </div>
          <div>
            <div className="fw-bold fs-5 lh-1">ExamPulse</div>
            <div className="small text-white-50">Online Assessment Platform</div>
          </div>
        </div>

        <div className="my-5" style={{ maxWidth: 480 }}>
          <span
            className="d-inline-block px-3 py-1 rounded-pill small fw-semibold mb-3"
            style={{ background: "rgba(255,255,255,0.12)", color: "#e0e7ff" }}
          >
            University Examination Portal
          </span>
          <h1 className="fw-bold display-6 mb-3" style={{ letterSpacing: "-0.025em" }}>
            Modern, secure online exams built for clarity and fairness.
          </h1>
          <p className="text-white-50 mb-4" style={{ fontSize: "1.02rem", lineHeight: 1.6 }}>
            Manage question banks, schedule timed examinations, grade programming
            responses manually, and track student performance in one unified workspace.
          </p>

          <div className="d-grid gap-3">
            <div className="ep-auth-feature">
              <div className="ep-auth-feature-icon"><IconShield size={18} /></div>
              <div>
                <div className="fw-semibold small text-white">Server-Side Evaluation</div>
                <div className="small text-white-50">Answer keys never leave the server; one attempt enforced per student.</div>
              </div>
            </div>
            <div className="ep-auth-feature">
              <div className="ep-auth-feature-icon"><IconClock size={18} /></div>
              <div>
                <div className="fw-semibold small text-white">Live Timed Examinations</div>
                <div className="small text-white-50">Real-time countdown timer with automatic submission when time ends.</div>
              </div>
            </div>
            <div className="ep-auth-feature">
              <div className="ep-auth-feature-icon"><IconChart size={18} /></div>
              <div>
                <div className="fw-semibold small text-white">Instant Results &amp; Analytics</div>
                <div className="small text-white-50">Automatic MCQ scoring, grade generation, and visual progress insights.</div>
              </div>
            </div>
          </div>
        </div>

        <div className="small text-white-50">
          Powered by Spring Boot Microservices, Kafka &amp; MySQL
        </div>
      </div>

      {/* Right Auth Form Panel */}
      <div className="ep-auth-panel">
        <div className="ep-auth-card">
          <div className="d-lg-none d-flex align-items-center justify-content-center gap-2 mb-4">
            <div className="ep-brand-mark"><IconLogo size={20} /></div>
            <span className="fw-bold fs-4 text-dark">ExamPulse</span>
          </div>

          <h3 className="fw-bold mb-1" style={{ letterSpacing: "-0.02em" }}>
            {isRegister ? "Create your account" : "Welcome back"}
          </h3>
          <p className="text-muted small mb-4">
            {isRegister
              ? "Register to access scheduled exams and performance reports."
              : "Enter your credentials to access your dashboard."}
          </p>

          <div className="ep-segmented">
            <button
              type="button"
              className={!isRegister ? "active" : ""}
              onClick={() => {
                setIsRegister(false);
                setError("");
              }}
            >
              Sign In
            </button>
            <button
              type="button"
              className={isRegister ? "active" : ""}
              onClick={() => {
                setIsRegister(true);
                setError("");
              }}
            >
              Create Account
            </button>
          </div>

          {error && <div className="alert alert-danger py-2 small rounded-3">{error}</div>}

          <form onSubmit={handleSubmit}>
            {isRegister && (
              <div className="mb-3">
                <label className="form-label">Full Name</label>
                <input
                  className="form-control"
                  placeholder="Enter your full name"
                  value={fullName}
                  onChange={(e) => setFullName(e.target.value)}
                  required
                />
              </div>
            )}

            <div className="mb-3">
              <label className="form-label">Email Address</label>
              <input
                type="email"
                className="form-control"
                placeholder="name@university.edu"
                value={email}
                onChange={(e) => setEmail(e.target.value)}
                required
              />
            </div>

            <div className="mb-3">
              <label className="form-label">Password</label>
              <input
                type="password"
                className="form-control"
                placeholder="Enter your password"
                value={password}
                onChange={(e) => setPassword(e.target.value)}
                required
                minLength={6}
              />
            </div>

            {isRegister && (
              <div className="mb-3">
                <label className="form-label">Account Role</label>
                <select
                  className="form-select"
                  value={role}
                  onChange={(e) => setRole(e.target.value)}
                >
                  <option value="STUDENT">Student</option>
                  <option value="FACULTY">Faculty</option>
                </select>
              </div>
            )}

            <button className="btn btn-primary w-100 py-2 mt-2" disabled={loading}>
              {loading ? "Signing in..." : isRegister ? "Create Account" : "Sign In"}
            </button>
          </form>

          <p className="text-center text-muted small mt-4 mb-0">
            Protected by JWT authentication &amp; role-based access control.
          </p>
        </div>
      </div>
    </div>
  );
}
