// src/pages/Attendance.jsx
import React, { useState, useEffect } from "react";
import { RefreshCw, Download } from "lucide-react";
import LoadingSpinner from "../components/LoadingSpinner";
import attendanceService from "../services/attendanceService";
import schoolService from "../services/schoolService";
// import auth context if you have it
import { useAuth } from "../context/AuthContext";

const Attendance = () => {
  // const { user } = useAuth(); // if auth exists

  const [attendance, setAttendance] = useState([]);
  const [loading, setLoading] = useState(true);
  const [refreshing, setRefreshing] = useState(false);
  const [todayCount, setTodayCount] = useState(0);

  // ✅ FILTER STATES
  const [filters, setFilters] = useState({
    classId: "",
    sectionId: "",
  });

  const [classes, setClasses] = useState([]);
  const [sections, setSections] = useState([]);

  // =============================
  // INITIAL LOAD
  // =============================
  useEffect(() => {
    fetchTodaysAttendance();
    fetchClasses();

    const interval = setInterval(fetchTodaysAttendance, 30000);
    return () => clearInterval(interval);
  }, []);

  // =============================
  // FETCH CLASSES
  // =============================
  const fetchClasses = async () => {
    try {
      const schoolId = 1; // user?.schoolId || 1
      const data = await schoolService.getClassesBySchool(schoolId);
      setClasses(data);
    } catch (error) {
      console.error("Error fetching classes:", error);
    }
  };

  // =============================
  // FETCH SECTIONS ON CLASS CHANGE
  // =============================
  const handleClassChange = async (classId) => {
    setFilters({ classId, sectionId: "" });

    if (!classId) {
      setSections([]);
      return;
    }

    try {
      const data = await schoolService.getSectionsByClass(classId);
      setSections(data);
    } catch (error) {
      console.error("Error fetching sections:", error);
    }
  };

  // =============================
  // FETCH ATTENDANCE
  // =============================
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

  // =============================
  // EXPORT CSV
  // =============================
  const handleExport = () => {
    const headers = [
      "Student Name",
      "RFID UID",
      "Class",
      "Section",
      "Check-in Time",
      "Status",
      "Fee Status",
    ];

    const rows = attendance.map((record) => [
      record.student?.studentName || "N/A",
      record.rfidUid,
      record.student?.classEntity?.className,
      record.student?.section?.sectionName,
      record.checkInTime,
      record.status,
      record.feeStatusAtScan,
    ]);

    const csvContent = [headers.join(","), ...rows.map(r => r.join(","))].join("\n");

    const blob = new Blob([csvContent], { type: "text/csv" });
    const url = window.URL.createObjectURL(blob);
    const a = document.createElement("a");
    a.href = url;
    a.download = `attendance_${new Date().toISOString().split("T")[0]}.csv`;
    a.click();
  };

  // =============================
  // FILTER ATTENDANCE (FRONTEND)
  // =============================
  const filteredAttendance = attendance.filter((record) => {
    if (filters.classId && record.student?.classEntity?.id !== Number(filters.classId)) {
      return false;
    }
    if (filters.sectionId && record.student?.section?.id !== Number(filters.sectionId)) {
      return false;
    }
    return true;
  });

  if (loading) {
    return <LoadingSpinner message="Loading today's attendance..." />;
  }

  // =============================
  // STYLES
  // =============================
  const containerStyle = { padding: "2rem" };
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
    boxShadow: "0 1px 3px rgba(0,0,0,0.1)",
    border: "1px solid #e5e7eb",
  };

  return (
    <div style={containerStyle}>
      {/* HEADER */}
      <div style={headerStyle}>
        <div>
          <h1 style={{ fontSize: "2rem", fontWeight: 700 }}>Today's Attendance</h1>
          <p style={{ color: "#6b7280", fontSize: "0.875rem" }}>
            {new Date().toLocaleDateString("en-US", {
              weekday: "long",
              year: "numeric",
              month: "long",
              day: "numeric",
            })}
          </p>
          <p style={{ color: "#10b981", fontWeight: 600, marginTop: "0.5rem" }}>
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
        {/* ✅ FILTER UI */}
        <div style={{ display: "flex", gap: "1rem", marginBottom: "1.5rem" }}>
          <select
            value={filters.classId}
            onChange={(e) => handleClassChange(e.target.value)}
            className="form-select"
            style={{ width: "200px" }}
          >
            <option value="">All Classes</option>
            {classes.map((cls) => (
              <option key={cls.id} value={cls.id}>
                {cls.className}
              </option>
            ))}
          </select>

          <select
            value={filters.sectionId}
            onChange={(e) =>
              setFilters({ ...filters, sectionId: e.target.value })
            }
            className="form-select"
            style={{ width: "200px" }}
            disabled={!filters.classId}
          >
            <option value="">All Sections</option>
            {sections.map((sec) => (
              <option key={sec.id} value={sec.id}>
                {sec.sectionName}
              </option>
            ))}
          </select>
        </div>

        {filteredAttendance.length === 0 ? (
          <div style={{ textAlign: "center", padding: "3rem", color: "#6b7280" }}>
            No attendance records found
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
                {filteredAttendance.map((record, index) => (
                  <tr key={record.id}>
                    <td>{index + 1}</td>
                    <td>{record.student?.studentName || "N/A"}</td>
                    <td style={{ fontFamily: "monospace" }}>{record.rfidUid}</td>
                    <td>
                      {record.student?.classEntity?.className} -{" "}
                      {record.student?.section?.sectionName}
                    </td>
                    <td>{record.checkInTime}</td>

                    {/* ✅ UPDATED STATUS BADGE */}
                    <td>
                      <span
                        className={`badge ${
                          record.status === "PRESENT"
                            ? "badge-success"
                            : record.status === "LATE"
                            ? "badge-warning"
                            : record.status === "PRESENT_UNPAID"
                            ? "badge-unpaid"
                            : "badge-danger"
                        }`}
                      >
                        {record.status === "PRESENT"
                          ? "🟢 Present"
                          : record.status === "LATE"
                          ? "🟠 Late"
                          : record.status === "PRESENT_UNPAID"
                          ? "🟡 Unpaid"
                          : "🔴 Absent"}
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
