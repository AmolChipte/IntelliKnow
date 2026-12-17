import "server-only";
import { connection } from "next/server";
import { request } from "@/services/request";
import { Conversation, Message, PdfFile, Provider, UsageTotal } from "@/types";

// In Docker, "localhost" is the frontend container itself, so the server needs the backend's service name.
// Without Docker, both run on the same computer and the browser URL works here too.
const API_URL = process.env.INTERNAL_API_URL || process.env.NEXT_PUBLIC_API_URL || "http://localhost:8080";

async function get<T>(path: string): Promise<T> {
  // Load fresh data on every request, not once during the build
  await connection();
  return request<T>(API_URL, path, { cache: "no-store" });
}

export function getProviders() {
  return get<Provider[]>("/chat/providers");
}

export function getConversations() {
  return get<Conversation[]>("/conversations");
}

export function getMessages(conversationId: string) {
  return get<Message[]>(`/conversations/${encodeURIComponent(conversationId)}/messages`);
}

export function getPdfFiles() {
  return get<PdfFile[]>("/documents");
}

export function getUsageTotals() {
  return get<UsageTotal[]>("/usage");
}
