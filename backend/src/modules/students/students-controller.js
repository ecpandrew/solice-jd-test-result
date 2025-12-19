const asyncHandler = require("express-async-handler");
const { getAllStudents, addNewStudent, getStudentDetail, setStudentStatus, updateStudent } = require("./students-service");

const handleGetAllStudents = asyncHandler(async (req, res) => {
const { page, limit, q, status } = req.query;

  const data = await getAllStudents({
    page: page ? Number(page) : undefined,
    limit: limit ? Number(limit) : undefined,
    q: q ? String(q) : undefined,
    status: status ? String(status) : undefined,
  });

  res.status(200).json({
    success: true,
    message: "Students fetched successfully",
    data,
  });
});

const handleAddStudent = asyncHandler(async (req, res) => {
  const payload = req.body;

  if (!payload || Object.keys(payload).length === 0) {
    res.status(400);
    throw new Error("Request body is required");
  }
  if (!payload.name || !payload.email) {
    res.status(400);
    throw new Error("name and email are required");
  }

  const created = await addNewStudent(payload);
  res.status(201).json({ success: true, data: created });
});

const handleUpdateStudent = asyncHandler(async (req, res) => {
  const { id } = req.params;
  const payload = req.body;

  if (!id) {
    res.status(400);
    throw new Error("Student id is required");
  }
  if (!payload || Object.keys(payload).length === 0) {
    res.status(400);
    throw new Error("Request body is required");
  }

  const updated = await updateStudent(id, payload);
  if (!updated) {
    res.status(404);
    throw new Error("Student not found");
  }

  res.status(200).json({ success: true, data: updated });
});

const handleGetStudentDetail = asyncHandler(async (req, res) => {
  const { id } = req.params;

  if (!id) {
    res.status(400);
    throw new Error("Student id is required");
  }

  const student = await getStudentDetail(id);

  // se seu service retornar null quando não existe:
  if (!student) {
    res.status(404);
    throw new Error("Student not found");
  }

  res.status(200).json({
    success: true,
    message: "Student detail fetched successfully",
    data: student,
  });
});

const handleStudentStatus = asyncHandler(async (req, res) => {
    //write your code

});

module.exports = {
    handleGetAllStudents,
    handleGetStudentDetail,
    handleAddStudent,
    handleStudentStatus,
    handleUpdateStudent,
};
