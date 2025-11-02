// src/pages/Students.jsx
import React, { useState, useEffect } from "react";
import { useNavigate } from "react-router-dom";
import { UserPlus, Edit, Trash2, Search } from "lucide-react";
import LoadingSpinner from "../components/LoadingSpinner";
import studentService from "../services/studentService";

const Students = () => {
  const navigate = useNavigate();
  const [students, setStudents] = useState([]);
  const [filteredStudents, setFilteredStudents] = useState([]);
  const [loading, setLoading] = useState(true);
  const [searchTerm, setSearchTerm] = useState("");
  const [filterFee, setFilterFee] = useState("ALL");

  useEffect(() => {
    fetchStudents();
  }, []);

  useEffect(() => {
    filterStudentsList();
  }, [searchTerm, filterFee, students]);

  const fetchStudents = async () => {
    try {
      setLoading(true);
      const data = await studentService.getAllStudents();
      setStudents(data);
      setFilteredStudents(data);
    } catch (error) {
      console.error("Error fetching students:", error);
      alert("Failed to fetch students");
    } finally {
      setLoading(false);
    }
  };

  const filterStudentsList = () => {
    let filtered = [...students];

    // Search filter
    if (searchTerm) {
      filtered = filtered.filter(
        (student) =>
          student.studentName
            .toLowerCase()
            .includes(searchTerm.toLowerCase()) ||
          student.rfidUid.toLowerCase().includes(searchTerm.toLowerCase()) ||
          student.rollNumber?.toLowerCase().includes(searchTerm.toLowerCase())
      );
    }

    // Fee filter
    if (filterFee !== "ALL") {
      filtered = filtered.filter((student) => student.feePaid === filterFee);
    }

    setFilteredStudents(filtered);
  };

  const handleDelete = async (id, name) => {
    if (window.confirm(`Are you sure you want to delete ${name}?`)) {
      try {
        await studentService.deleteStudent(id);
        alert("Student deleted successfully");
        fetchStudents();
      } catch (error) {
        console.error("Error deleting student:", error);
        alert("Failed to delete student");
      }
    }
  };

  if (loading) {
    return <LoadingSpinner message="Loading students..." />;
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

  const filterBarStyle = {
    display: "flex",
    gap: "1rem",
    marginBottom: "1.5rem",
    flexWrap: "wrap",
  };

  const searchBoxStyle = {
    display: "flex",
    alignItems: "center",
    backgroundColor: "white",
    border: "1px solid #e5e7eb",
    borderRadius: "0.5rem",
    padding: "0.5rem 1rem",
    flex: 1,
    minWidth: "250px",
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
            Students
          </h1>
          <p style={{ color: "#6b7280", fontSize: "0.875rem" }}>
            Total: {filteredStudents.length} students
          </p>
        </div>
        <button
          className="btn btn-primary"
          onClick={() => navigate("/students/add")}
        >
          <UserPlus size={18} />
          Add Student
        </button>
      </div>

      {/* Filters */}
      <div style={filterBarStyle}>
        <div style={searchBoxStyle}>
          <Search size={18} color="#6b7280" />
          <input
            type="text"
            placeholder="Search by name, RFID, or roll number..."
            value={searchTerm}
            onChange={(e) => setSearchTerm(e.target.value)}
            style={{
              border: "none",
              outline: "none",
              marginLeft: "0.5rem",
              flex: 1,
              fontSize: "0.875rem",
            }}
          />
        </div>

        <select
          value={filterFee}
          onChange={(e) => setFilterFee(e.target.value)}
          className="form-select"
          style={{ width: "200px" }}
        >
          <option value="ALL">All Students</option>
          <option value="YES">Fee Paid</option>
          <option value="NO">Fee Unpaid</option>
        </select>
      </div>

      {/* Students Table */}
      <div style={cardStyle}>
        {filteredStudents.length === 0 ? (
          <p style={{ textAlign: "center", color: "#6b7280", padding: "2rem" }}>
            No students found
          </p>
        ) : (
          <div style={{ overflowX: "auto" }}>
            <table className="table">
              <thead>
                <tr>
                  <th>RFID UID</th>
                  <th>Name</th>
                  <th>Roll No.</th>
                  <th>Class & Section</th>
                  <th>Phone</th>
                  <th>Fee Status</th>
                  <th>Actions</th>
                </tr>
              </thead>
              <tbody>
                {filteredStudents.map((student) => (
                  <tr key={student.id}>
                    <td
                      style={{ fontFamily: "monospace", fontSize: "0.875rem" }}
                    >
                      {student.rfidUid}
                    </td>
                    <td style={{ fontWeight: "500" }}>{student.studentName}</td>
                    <td>{student.rollNumber}</td>
                    <td>
                      {student.classEntity?.className} -{" "}
                      {student.section?.sectionName}
                    </td>
                    <td>{student.phone || "-"}</td>
                    <td>
                      <span
                        className={`badge ${
                          student.feePaid === "YES"
                            ? "badge-success"
                            : "badge-danger"
                        }`}
                      >
                        {student.feePaid === "YES" ? "✓ Paid" : "✗ Unpaid"}
                      </span>
                    </td>

                    <td>
                      <div style={{ display: "flex", gap: "0.5rem" }}>
                        <button
                          className="btn btn-secondary"
                          onClick={() =>
                            navigate(`/students/edit/${student.id}`)
                          }
                          style={{ padding: "0.5rem", fontSize: "0.75rem" }}
                        >
                          <Edit size={14} />
                        </button>

                        <button
                          className="btn btn-danger"
                          onClick={() =>
                            handleDelete(student.id, student.studentName)
                          }
                          style={{ padding: "0.5rem", fontSize: "0.75rem" }}
                        >
                          <Trash2 size={14} />
                        </button>
                      </div>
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

export default Students;
