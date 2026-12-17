import { request } from "@/services/request";
import { ChatAnswer, ChatRequest, Conversation, PdfFile } from "@/types";

// Address of the backend as seen by the user's browser
const API_URL = process.env.NEXT_PUBLIC_API_URL || "http://localhost:8080";

function sendJson<T>(method: string, path: string, data: object) {
  return request<T>(API_URL, path, {
    method,
    headers: { "Content-Type": "application/json" },
    body: JSON.stringify(data),
  });
}

export function sendMessage(data: ChatRequest) {
  return sendJson<ChatAnswer>("POST", "/chat", data);
}

export function renameConversation(id: string, title: string) {
  return sendJson<Conversation>("PUT", `/conversations/${id}`, { title });
}

export function deleteConversation(id: string) {
  return request<void>(API_URL, `/conversations/${id}`, { method: "DELETE" });
}

export function uploadPdf(file: File) {
  const formData = new FormData();
  formData.append("file", file);
  return request<PdfFile>(API_URL, "/documents", { method: "POST", body: formData });
}

export function deletePdf(id: string) {
  return request<void>(API_URL, `/documents/${id}`, { method: "DELETE" });
}

// Browsers open the PDF at the page given after #page=
export function getPdfLink(id: string, page: number) {
  return `${API_URL}/api/documents/${id}/file#page=${page}`;
}
