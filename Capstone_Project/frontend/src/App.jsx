import React, { useState } from "react";
import { clearAuth, getUser } from "./api.js";
import LoginPage from "./pages/LoginPage.jsx";
import QuestionBankPage from "./pages/QuestionBankPage.jsx";
import ExamsPage from "./pages/ExamsPage.jsx";
import GradingPage from "./pages/GradingPage.jsx";
import StudentExamsPage from "./pages/StudentExamsPage.jsx";
import ResultsPage from "./pages/ResultsPage.jsx";
import AnalyticsPage from "./pages/AnalyticsPage.jsx";
import NotificationsPage from "./pages/NotificationsPage.jsx";
import {
  IconLogo,
  IconHome,
  IconBank,
  IconCalendar,
  IconCode,
  IconPlay,
  IconAward,
  IconChart,
  IconBell,
  IconLogout,
  IconMenu
} from "./components/Icons.jsx";

const PAGE_TITLES = {
  dashboard: "Dashboard Overview",
  questions: "Question Bank",
  exams: "Exams & Scheduling",
  grading: "Manual Evaluation",
  take: "Available Examinations",
  results: "Results",
  analytics: "Performance Analytics",
  notifications: "Notifications"
};

export default function App() {
  const [user, setUser] = useState(getUser());
  const [tab, setTab] = useState("dashboard");
  const [mobileOpen, setMobileOpen] = useState(false);

  if (!user) {
    return (
      <LoginPage
        onLogin={(authData) => {
          setUser({
            userId: authData.userId,
            fullName: authData.fullName,
            email: authData.email,
            role: authData.role
          });
          setTab("dashboard");
        }}
      />
    );
  }

  const isStaff = user.role === "FACULTY" || user.role === "ADMIN";
  const initials = (user.fullName || user.email || "U")
    .split(" ")
    .map((p) => p[0])
    .join("")
    .slice(0, 2)
    .toUpperCase();
  const firstName = (user.fullName || "User").split(" ")[0];

  function go(nextTab) {
    setTab(nextTab);
    setMobileOpen(false);
    window.scrollTo({ top: 0, behavior: "smooth" });
  }

  function handleLogout() {
    clearAuth();
    setUser(null);
    setTab("dashboard");
    setMobileOpen(false);
  }

  return (
    <div className="ep-shell">
      {/* Mobile Sidebar Backdrop */}
      <div
        className={`ep-backdrop ${mobileOpen ? "show" : ""}`}
        onClick={() => setMobileOpen(false)}
      />

      {/* Sidebar */}
      <aside className={`ep-sidebar ${mobileOpen ? "open" : ""}`}>
        <div className="ep-sidebar-brand" onClick={() => go("dashboard")}>
          <div className="ep-brand-mark">
            <IconLogo size={20} />
          </div>
          <div>
            <div className="fw-bold text-white lh-1" style={{ fontSize: "1.02rem" }}>
              ExamPulse
            </div>
            <div style={{ fontSize: "0.7rem", color: "#94a3b8" }}>Assessment Suite</div>
          </div>
        </div>

        <div className="ep-nav-section">Workspace</div>
        <button className={`ep-nav-btn ${tab === "dashboard" ? "active" : ""}`} onClick={() => go("dashboard")}>
          <IconHome /> Dashboard
        </button>

        {isStaff ? (
          <>
            <div className="ep-nav-section">Faculty Tools</div>
            <button className={`ep-nav-btn ${tab === "questions" ? "active" : ""}`} onClick={() => go("questions")}>
              <IconBank /> Question Bank
            </button>
            <button className={`ep-nav-btn ${tab === "exams" ? "active" : ""}`} onClick={() => go("exams")}>
              <IconCalendar /> Exams &amp; Schedule
            </button>
            <button className={`ep-nav-btn ${tab === "grading" ? "active" : ""}`} onClick={() => go("grading")}>
              <IconCode /> Manual Grading
            </button>
          </>
        ) : (
          <>
            <div className="ep-nav-section">Examinations</div>
            <button className={`ep-nav-btn ${tab === "take" ? "active" : ""}`} onClick={() => go("take")}>
              <IconPlay /> Take Exam
            </button>
          </>
        )}

        <div className="ep-nav-section">Insights</div>
        <button className={`ep-nav-btn ${tab === "results" ? "active" : ""}`} onClick={() => go("results")}>
          <IconAward /> Results
        </button>
        <button className={`ep-nav-btn ${tab === "analytics" ? "active" : ""}`} onClick={() => go("analytics")}>
          <IconChart /> Analytics
        </button>
        <button className={`ep-nav-btn ${tab === "notifications" ? "active" : ""}`} onClick={() => go("notifications")}>
          <IconBell /> Notifications
        </button>

        <div className="ep-sidebar-footer">
          <div className="ep-user-pill">
            <div className="ep-avatar">{initials}</div>
            <div className="overflow-hidden">
              <div className="text-white fw-semibold small text-truncate">{user.fullName}</div>
              <div style={{ fontSize: "0.72rem", color: "#94a3b8" }} className="text-truncate">
                {user.email}
              </div>
            </div>
          </div>
          <button
            className="btn btn-sm w-100 d-flex align-items-center justify-content-center gap-2"
            style={{ background: "rgba(255,255,255,0.08)", color: "#e2e8f0", border: "1px solid rgba(255,255,255,0.1)" }}
            onClick={handleLogout}
          >
            <IconLogout size={15} /> Sign Out
          </button>
        </div>
      </aside>

      {/* Main Content */}
      <div className="ep-main">
        <header className="ep-topbar">
          <div className="d-flex align-items-center gap-2">
            <button
              className="btn btn-light btn-sm ep-mobile-toggle"
              onClick={() => setMobileOpen(!mobileOpen)}
              aria-label="Toggle menu"
            >
              <IconMenu />
            </button>
            <h5 className="mb-0 fw-bold" style={{ letterSpacing: "-0.015em" }}>
              {PAGE_TITLES[tab]}
            </h5>
          </div>
          <div className="d-flex align-items-center gap-2">
            <span className="ep-badge ep-badge-green d-none d-sm-inline-flex">
              <span
                style={{ width: 7, height: 7, borderRadius: "50%", background: "#059669", display: "inline-block" }}
              />
              System Online
            </span>
            <span className="ep-badge ep-badge-indigo">{user.role}</span>
          </div>
        </header>

        <main className="ep-content">
          {tab === "dashboard" && (
            <div>
              <div className="ep-hero-banner mb-4">
                <div className="d-flex flex-wrap justify-content-between align-items-center gap-3 position-relative" style={{ zIndex: 1 }}>
                  <div>
                    <div className="small text-white-50 fw-medium mb-1">
                      {isStaff ? "Faculty & Administration Workspace" : "Student Examination Portal"}
                    </div>
                    <h2 className="fw-bold mb-2" style={{ letterSpacing: "-0.025em" }}>
                      Welcome back, {firstName}
                    </h2>
                    <p className="mb-0 text-white-50" style={{ maxWidth: 540 }}>
                      {isStaff
                        ? "Create and curate question banks, schedule timed exams, manually grade programming submissions, and monitor performance."
                        : "Attend scheduled examinations with live timing, view your evaluated results, and track your academic growth."}
                    </p>
                  </div>
                  <button
                    className="btn btn-light text-primary fw-semibold px-4 py-2"
                    onClick={() => go(isStaff ? "exams" : "take")}
                  >
                    {isStaff ? "Create New Exam" : "Browse Exams"}
                  </button>
                </div>
              </div>

              <div className="row g-3 mb-4">
                {isStaff ? (
                  <>
                    <div className="col-md-6 col-xl-3">
                      <div className="ep-card ep-card-hover h-100" style={{ cursor: "pointer" }} onClick={() => go("questions")}>
                        <div className="ep-card-body">
                          <div className="ep-icon-box ep-icon-indigo mb-3"><IconBank size={20} /></div>
                          <h6 className="fw-bold mb-1">Question Bank</h6>
                          <p className="text-muted small mb-0">Add, edit, filter, and manage MCQ &amp; programming questions.</p>
                        </div>
                      </div>
                    </div>
                    <div className="col-md-6 col-xl-3">
                      <div className="ep-card ep-card-hover h-100" style={{ cursor: "pointer" }} onClick={() => go("exams")}>
                        <div className="ep-card-body">
                          <div className="ep-icon-box ep-icon-green mb-3"><IconCalendar size={20} /></div>
                          <h6 className="fw-bold mb-1">Exams &amp; Schedule</h6>
                          <p className="text-muted small mb-0">Configure start/end windows, durations, and question sets.</p>
                        </div>
                      </div>
                    </div>
                    <div className="col-md-6 col-xl-3">
                      <div className="ep-card ep-card-hover h-100" style={{ cursor: "pointer" }} onClick={() => go("grading")}>
                        <div className="ep-card-body">
                          <div className="ep-icon-box ep-icon-amber mb-3"><IconCode size={20} /></div>
                          <h6 className="fw-bold mb-1">Manual Grading</h6>
                          <p className="text-muted small mb-0">Review submitted code safely and assign manual marks.</p>
                        </div>
                      </div>
                    </div>
                    <div className="col-md-6 col-xl-3">
                      <div className="ep-card ep-card-hover h-100" style={{ cursor: "pointer" }} onClick={() => go("analytics")}>
                        <div className="ep-card-body">
                          <div className="ep-icon-box ep-icon-sky mb-3"><IconChart size={20} /></div>
                          <h6 className="fw-bold mb-1">Analytics</h6>
                          <p className="text-muted small mb-0">View average scores, highest marks, and exam trends.</p>
                        </div>
                      </div>
                    </div>
                  </>
                ) : (
                  <>
                    <div className="col-md-4">
                      <div className="ep-card ep-card-hover h-100" style={{ cursor: "pointer" }} onClick={() => go("take")}>
                        <div className="ep-card-body">
                          <div className="ep-icon-box ep-icon-indigo mb-3"><IconPlay size={20} /></div>
                          <h6 className="fw-bold mb-1">Take an Exam</h6>
                          <p className="text-muted small mb-0">Start scheduled tests with live countdown timer and auto-submit.</p>
                        </div>
                      </div>
                    </div>
                    <div className="col-md-4">
                      <div className="ep-card ep-card-hover h-100" style={{ cursor: "pointer" }} onClick={() => go("results")}>
                        <div className="ep-card-body">
                          <div className="ep-icon-box ep-icon-green mb-3"><IconAward size={20} /></div>
                          <h6 className="fw-bold mb-1">My Results</h6>
                          <p className="text-muted small mb-0">Review MCQ and programming scores, percentages, and grades.</p>
                        </div>
                      </div>
                    </div>
                    <div className="col-md-4">
                      <div className="ep-card ep-card-hover h-100" style={{ cursor: "pointer" }} onClick={() => go("analytics")}>
                        <div className="ep-card-body">
                          <div className="ep-icon-box ep-icon-sky mb-3"><IconChart size={20} /></div>
                          <h6 className="fw-bold mb-1">Performance Analytics</h6>
                          <p className="text-muted small mb-0">Track total exams, average score, highest score, and chart.</p>
                        </div>
                      </div>
                    </div>
                  </>
                )}
              </div>

              <div className="ep-card">
                <div className="ep-card-header">
                  <span>Microservices &amp; API Documentation (Local)</span>
                  <span className="ep-badge ep-badge-slate">6 Services + Eureka</span>
                </div>
                <div className="ep-card-body d-flex flex-wrap gap-2">
                  {[
                    ["Eureka Registry", "http://localhost:8761"],
                    ["Auth API", "http://localhost:8081/swagger-ui.html"],
                    ["Question API", "http://localhost:8082/swagger-ui.html"],
                    ["Exam API", "http://localhost:8083/swagger-ui.html"],
                    ["Assessment API", "http://localhost:8084/swagger-ui.html"],
                    ["Result API", "http://localhost:8085/swagger-ui.html"],
                    ["Notification API", "http://localhost:8086/swagger-ui.html"]
                  ].map(([label, href]) => (
                    <a
                      key={label}
                      href={href}
                      target="_blank"
                      rel="noreferrer"
                      className="btn btn-sm btn-light border"
                    >
                      {label}
                    </a>
                  ))}
                </div>
              </div>
            </div>
          )}

          {tab === "questions" && isStaff && <QuestionBankPage />}
          {tab === "exams" && isStaff && <ExamsPage />}
          {tab === "grading" && isStaff && <GradingPage />}
          {tab === "take" && !isStaff && <StudentExamsPage />}
          {tab === "results" && <ResultsPage user={user} />}
          {tab === "analytics" && <AnalyticsPage user={user} />}
          {tab === "notifications" && <NotificationsPage user={user} />}
        </main>
      </div>
    </div>
  );
}
