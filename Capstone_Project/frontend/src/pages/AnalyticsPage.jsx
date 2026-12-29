import React, { useEffect, useRef, useState } from "react";
import Chart from "chart.js/auto";
import { apiRequest } from "../api.js";
import { IconBank, IconChart, IconAward } from "../components/Icons.jsx";

// Student Performance Analytics: total exams, average, highest score, and ONE bar chart
export default function AnalyticsPage({ user }) {
  const [stats, setStats] = useState(null);
  const [error, setError] = useState("");
  const canvasRef = useRef(null);
  const chartRef = useRef(null);
  const isStaff = user.role === "FACULTY" || user.role === "ADMIN";

  useEffect(() => {
    async function load() {
      try {
        const path = isStaff ? "/api/results/analytics/all" : "/api/results/analytics";
        const data = await apiRequest(path);
        setStats(data);
      } catch (err) {
        setError(err.message);
      }
    }
    load();
  }, [isStaff]);

  useEffect(() => {
    if (!stats || !canvasRef.current || stats.scores.length === 0) return;
    if (chartRef.current) {
      chartRef.current.destroy();
    }

    const labels = stats.scores.map((s, i) => `${s.examTitle} (#${i + 1})`);
    const values = stats.scores.map((s) => s.percentage);

    chartRef.current = new Chart(canvasRef.current, {
      type: "bar",
      data: {
        labels,
        datasets: [
          {
            label: "Score (%)",
            data: values,
            backgroundColor: "rgba(79, 70, 229, 0.85)",
            hoverBackgroundColor: "#4338ca",
            borderRadius: 8,
            maxBarThickness: 56
          }
        ]
      },
      options: {
        responsive: true,
        plugins: {
          legend: { display: false },
          tooltip: {
            backgroundColor: "#0f172a",
            padding: 10,
            cornerRadius: 8
          }
        },
        scales: {
          x: {
            grid: { display: false }
          },
          y: {
            beginAtZero: true,
            max: 100,
            grid: { color: "#eef2f7" },
            ticks: { callback: (v) => `${v}%` }
          }
        }
      }
    });

    return () => {
      if (chartRef.current) {
        chartRef.current.destroy();
      }
    };
  }, [stats]);

  return (
    <div>
      <div className="mb-4">
        <h4 className="fw-bold mb-1">
          {isStaff ? "Overall Performance Analytics" : "My Performance Analytics"}
        </h4>
        <p className="text-muted small mb-0">Summary metrics and score distribution across completed examinations.</p>
      </div>
      {error && <div className="alert alert-danger py-2 small rounded-3">{error}</div>}

      {stats && (
        <>
          <div className="row g-3 mb-4">
            <div className="col-md-4">
              <div className="ep-card h-100">
                <div className="ep-card-body d-flex align-items-center gap-3">
                  <div className="ep-icon-box ep-icon-indigo"><IconBank size={20} /></div>
                  <div>
                    <div className="text-muted small">Total Exams</div>
                    <div className="fs-2 fw-bold lh-1 mt-1">{stats.totalExams}</div>
                  </div>
                </div>
              </div>
            </div>
            <div className="col-md-4">
              <div className="ep-card h-100">
                <div className="ep-card-body d-flex align-items-center gap-3">
                  <div className="ep-icon-box ep-icon-sky"><IconChart size={20} /></div>
                  <div>
                    <div className="text-muted small">Average Score</div>
                    <div className="fs-2 fw-bold lh-1 mt-1">{stats.averagePercentage}%</div>
                  </div>
                </div>
              </div>
            </div>
            <div className="col-md-4">
              <div className="ep-card h-100">
                <div className="ep-card-body d-flex align-items-center gap-3">
                  <div className="ep-icon-box ep-icon-green"><IconAward size={20} /></div>
                  <div>
                    <div className="text-muted small">Highest Score</div>
                    <div className="fs-2 fw-bold lh-1 mt-1">{stats.highestPercentage}%</div>
                  </div>
                </div>
              </div>
            </div>
          </div>

          <div className="ep-card">
            <div className="ep-card-header">
              <span>Score Percentage by Exam</span>
              <span className="ep-badge ep-badge-indigo">Bar Chart</span>
            </div>
            <div className="ep-card-body">
              {stats.scores.length > 0 ? (
                <canvas ref={canvasRef} height="100"></canvas>
              ) : (
                <div className="text-center py-5 text-muted small">
                  No exam scores to chart yet. Completed exam results will appear here automatically.
                </div>
              )}
            </div>
          </div>
        </>
      )}
    </div>
  );
}
