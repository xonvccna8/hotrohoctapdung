import { CONFIG_URL } from "./data.js";

const SESSION_KEY = "pet_ai_access_session";

export async function fetchAccessConfig() {
  const response = await fetch(CONFIG_URL, { cache: "no-store" });
  if (!response.ok) {
    const text = await response.text().catch(() => "");
    throw new Error(firebaseErrorMessage(response.status, text));
  }
  return response.json();
}

export async function loginWithPassword(password) {
  if (!password.trim()) {
    return { success: false, message: "Nhập mật khẩu nhé!" };
  }

  try {
    const config = await fetchAccessConfig();
    if (!config.enabled) {
      return { success: false, message: config.message || "App đang tạm khóa." };
    }
    const expectedPassword = String(config.password ?? "");
    if (password !== expectedPassword) {
      return { success: false, message: "Sai mật khẩu rồi." };
    }
    localStorage.setItem(
      SESSION_KEY,
      JSON.stringify({ password, version: Number(config.version || 1) }),
    );
    return { success: true, message: "" };
  } catch (error) {
    return { success: false, message: readableError(error) };
  }
}

export async function savedSessionIsValid() {
  const raw = localStorage.getItem(SESSION_KEY);
  if (!raw) {
    return { success: false, message: "Vui lòng đăng nhập." };
  }

  let session;
  try {
    session = JSON.parse(raw);
  } catch {
    clearSession();
    return { success: false, message: "Vui lòng đăng nhập." };
  }

  try {
    const config = await fetchAccessConfig();
    const valid =
      config.enabled &&
      session.password === String(config.password ?? "") &&
      Number(session.version) === Number(config.version || 1);

    if (!valid) {
      clearSession();
      return {
        success: false,
        message: config.message || "Phiên dùng đã hết hạn.",
      };
    }
    return { success: true, message: "" };
  } catch (error) {
    clearSession();
    return { success: false, message: readableError(error) };
  }
}

export function clearSession() {
  localStorage.removeItem(SESSION_KEY);
}

function readableError(error) {
  if (!navigator.onLine) {
    return "Thiết bị chưa có mạng. Bật Wi-Fi/dữ liệu rồi thử lại.";
  }
  return error?.message || "Không đọc được Firebase. Kiểm tra mạng hoặc quyền đọc database.";
}

function firebaseErrorMessage(responseCode, errorText) {
  if (
    responseCode === 401 ||
    responseCode === 403 ||
    /Permission denied/i.test(errorText)
  ) {
    return "Firebase đang chặn quyền đọc. Vào Realtime Database > Rules và bật .read cho pet_ai_access.";
  }
  if (responseCode === 404) {
    return "Không tìm thấy node pet_ai_access trên Firebase.";
  }
  return `Không đọc được Firebase. Mã lỗi: ${responseCode}.`;
}
