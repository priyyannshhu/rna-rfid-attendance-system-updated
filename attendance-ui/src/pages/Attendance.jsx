// src/pages/Attendance.jsx
import React, { useState, useEffect } from "react";
import { RefreshCw, Download } from "lucide-react";
import LoadingSpinner from "../components/LoadingSpinner";
import attendanceService from "../services/attendanceService";

const Attendance = () => {
  const [attendance, setAttendance] = useState([]);
  const [loading, setLoading] = useState(true);
  const [refreshing, setRefreshing] = useState(false);
  const [todayCount, setTodayCount] = useState(0);

  useEffect(() => {
    fetchTodaysAttendance();
    // Auto-refresh every 30 seconds
    const interval = setInterval(fetchTodaysAttendance, 30000);
    return () => clearInterval(interval);
  }, []);

  const fetchTodaysAttendance = async (showLoader = true) => {
    try {
      if (showLoader) setLoading(true);
      setRefreshing(true);

      const [records, countData] = await Promise.all([
        attendanceService.getTodaysAttendance(),
        attendanceService.getTodaysCount(),
      ]);

      setAttendance(records);
      setTodayCount(countData.count);
    } catch (error) {
      console.error("Error fetching attendance:", error);
    } finally {
      setLoading(false);
      setRefreshing(false);
    }
  };

  const handleExport = () => {
    // Simple CSV export
    const headers = [
      "Student Name",
      "RFID UID",
      "Check-in Time",
      "Status",
      "Fee Status",
    ];
    const rows = attendance.map((record) => [
      record.student?.studentName || "N/A",
      record.rfidUid,
      record.checkInTime,
      record.status,
      record.feeStatusAtScan,
    ]);

    const csvContent = [
      headers.join(","),
      ...rows.map((row) => row.join(",")),
    ].join("\n");

    const blob = new Blob([csvContent], { type: "text/csv" });
    const url = window.URL.createObjectURL(blob);
    const a = document.createElement("a");
    a.href = url;
    a.download = `attendance_${new Date().toISOString().split("T")[0]}.csv`;
    a.click();
  };

  if (loading) {
    return <LoadingSpinner message="Loading today's attendance..." />;
  }

  const containerStyle = {
    padding: "2rem",
  };

  const headerStyle = {
    display: "flex",
    justifyContent: "space-between",
    alignItems: "center",
    marginBottom: "2rem",
  };

  const cardStyle = {
    backgroundColor: "white",
    borderRadius: "0.75rem",
    padding: "1.5rem",
    boxShadow: "0 1px 3px 0 rgba(0, 0, 0, 0.1)",
    border: "1px solid #e5e7eb",
  };

  return (
    <div style={containerStyle}>
      <div style={headerStyle}>
        <div>
          <h1
            style={{
              fontSize: "2rem",
              fontWeight: "700",
              marginBottom: "0.5rem",
            }}
          >
            Today's Attendance
          </h1>
          <p style={{ color: "#6b7280", fontSize: "0.875rem" }}>
            {new Date().toLocaleDateString("en-US", {
              weekday: "long",
              year: "numeric",
              month: "long",
              day: "numeric",
            })}
          </p>
          <p
            style={{
              color: "#10b981",
              fontSize: "1rem",
              fontWeight: "600",
              marginTop: "0.5rem",
            }}
          >
            Present: {todayCount} students
          </p>
        </div>
        <div style={{ display: "flex", gap: "1rem" }}>
          <button
            className="btn btn-secondary"
            onClick={() => fetchTodaysAttendance(false)}
            disabled={refreshing}
          >
            <RefreshCw size={18} className={refreshing ? "spinning" : ""} />
            {refreshing ? "Refreshing..." : "Refresh"}
          </button>
          <button
            className="btn btn-primary"
            onClick={handleExport}
            disabled={attendance.length === 0}
          >
            <Download size={18} />
            Export CSV
          </button>
        </div>
      </div>

      <div style={cardStyle}>
        {attendance.length === 0 ? (
          <div
            style={{ textAlign: "center", padding: "3rem", color: "#6b7280" }}
          >
            <p style={{ fontSize: "1.25rem", marginBottom: "0.5rem" }}>
              No attendance records yet today
            </p>
            <p style={{ fontSize: "0.875rem" }}>
              Records will appear here when students scan their RFID cards
            </p>
          </div>
        ) : (
          <div style={{ overflowX: "auto" }}>
            <table className="table">
              <thead>
                <tr>
                  <th>#</th>
                  <th>Student Name</th>
                  <th>RFID UID</th>
                  <th>Class & Section</th>
                  <th>Check-in Time</th>
                  <th>Status</th>
                  <th>Fee Status</th>
                </tr>
              </thead>
              <tbody>
                {attendance.map((record, index) => (
                  <tr key={record.id}>
                    <td>{index + 1}</td>
                    <td style={{ fontWeight: "500" }}>
                      {record.student?.studentName || "N/A"}
                    </td>
                    <td
                      style={{ fontFamily: "monospace", fontSize: "0.875rem" }}
                    >
                      {record.rfidUid}
                    </td>
                    <td>
                      {record.student?.classEntity?.className} -{" "}
                      {record.student?.section?.sectionName}
                    </td>
                    <td>{record.checkInTime}</td>
                    <td>
                      <span
                        className={`badge ${
                          record.status === "PRESENT"
                            ? "badge-success"
                            : record.status === "LATE"
                            ? "badge-warning"
                            : "badge-danger"
                        }`}
                      >
                        {record.status}
                      </span>
                    </td>
                    <td>
                      <span
                        className={`badge ${
                          record.feeStatusAtScan === "PAID"
                            ? "badge-success"
                            : "badge-danger"
                        }`}
                      >
                        {record.feeStatusAtScan}
                      </span>
                    </td>
                  </tr>
                ))}
              </tbody>
            </table>
          </div>
        )}
      </div>
    </div>
  );
};

export default Attendance;
