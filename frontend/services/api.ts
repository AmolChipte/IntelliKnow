import { ChatAnswer, ChatRequest, Conversation, Message, PdfFile, Provider, UsageTotal } from "@/types";

const API_URL = process.env.NEXT_PUBLIC_API_URL || "http://localhost:8080";

// Calls the backend and throws the error message if something goes wrong
async function callApi(path: string, options?: RequestInit) {
  let response;
  try {
    response = await fetch(API_URL + "/api" + path, options);
  } catch {
    throw new Error("Backend is not running.");
  }

  if (!response.ok) {
    const error = await response.json().catch(() => ({}));
    throw new Error(error.message || "Something went wrong.");
  }

  // Delete requests do not return any data
  if (response.status === 204) {
    return null;
  }
  return response.json();
}

// Makes the options for sending JSON data
function jsonOptions(method: string, data: object) {
  return {
    method: method,
    headers: { "Content-Type": "application/json" },
    body: JSON.stringify(data),
  };
}

// Gets the AI providers for the dropdown
export function getProviders(): Promise<Provider[]> {
  return callApi("/chat/providers");
}

// Sends a question to the AI
export function sendMessage(request: ChatRequest): Promise<ChatAnswer> {
  return callApi("/chat", jsonOptions("POST", request));
}

// Gets all chats
export function getConversations(): Promise<Conversation[]> {
  return callApi("/conversations");
}

// Gets the messages of one chat
export function getMessages(id: number): Promise<Message[]> {
  return callApi("/conversations/" + id + "/messages");
}

// Changes the title of a chat
export function renameConversation(id: number, title: string): Promise<Conversation> {
  return callApi("/conversations/" + id, jsonOptions("PUT", { title }));
}

// Deletes a chat
export function deleteConversation(id: number) {
  return callApi("/conversations/" + id, { method: "DELETE" });
}

// Gets all uploaded PDFs
export function getPdfFiles(): Promise<PdfFile[]> {
  return callApi("/documents");
}

// Uploads a PDF
export function uploadPdf(file: File): Promise<PdfFile> {
  const formData = new FormData();
  formData.append("file", file);
  return callApi("/documents", { method: "POST", body: formData });
}

// Deletes a PDF
export function deletePdf(id: number) {
  return callApi("/documents/" + id, { method: "DELETE" });
}

// Gets the total tokens used by each provider
export function getUsageTotals(): Promise<UsageTotal[]> {
  return callApi("/usage");
}

// Link to open the PDF in a new tab
export function getPdfLink(id: number) {
  return API_URL + "/api/documents/" + id + "/file";
}
