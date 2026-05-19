/** Lấy payload từ response API chuẩn { success, data } hoặc format cũ. */
export const unwrap = (res) => {
  const body = res.data;
  if (body && typeof body === "object" && "success" in body && "data" in body) {
    return body.data;
  }
  return body;
};

export const apiMessage = (err) =>
  err.response?.data?.message || err.message || "Có lỗi xảy ra";
