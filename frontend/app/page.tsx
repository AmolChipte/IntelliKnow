"use client";

import { useEffect, useState } from "react";
import ChatForm from "@/components/ChatForm";
import ChatList from "@/components/ChatList";
import MessageList from "@/components/MessageList";
import PdfList from "@/components/PdfList";
import UsageList from "@/components/UsageList";
import * as api from "@/services/api";
import { Conversation, Message, PdfFile, Provider, UsageTotal } from "@/types";

// Main page. It keeps all the data and passes it to the components
export default function Home() {
  const [providers, setProviders] = useState<Provider[]>([]);
  const [provider, setProvider] = useState("ollama");
  const [conversations, setConversations] = useState<Conversation[]>([]);
  const [conversationId, setConversationId] = useState<number | null>(null);
  const [messages, setMessages] = useState<Message[]>([]);
  const [pdfFiles, setPdfFiles] = useState<PdfFile[]>([]);
  const [usageTotals, setUsageTotals] = useState<UsageTotal[]>([]);

  // "none", "all" or the id of one PDF
  const [searchIn, setSearchIn] = useState("none");

  const [loading, setLoading] = useState(false);
  const [uploading, setUploading] = useState(false);
  const [error, setError] = useState("");

  // Load everything once when the page opens
  useEffect(() => {
    loadPage();
  }, []);

  // Gets the providers, chats and documents from the backend
  async function loadPage() {
    try {
      setProviders(await api.getProviders());
      setConversations(await api.getConversations());
      setPdfFiles(await api.getPdfFiles());
      setUsageTotals(await api.getUsageTotals());
    } catch (error) {
      showError(error);
    }
  }

  // Shows the error message above the input box
  function showError(error: unknown) {
    setError((error as Error).message);
  }

  // Sends the question and shows the answer
  async function handleSend(text: string) {
    setError("");
    setLoading(true);
    setMessages([...messages, { role: "user", content: text, sources: "" }]);

    try {
      const result = await api.sendMessage({
        message: text,
        provider: provider,
        conversationId: conversationId,
        useDocuments: searchIn !== "none",
        // "none" and "all" are not numbers, so they become null
        documentId: Number(searchIn) || null,
      });

      setConversationId(result.conversationId);
      setMessages(await api.getMessages(result.conversationId));
      setConversations(await api.getConversations());
      setUsageTotals(await api.getUsageTotals());
    } catch (error) {
      showError(error);
    }
    setLoading(false);
  }

  // Clears the screen for a new chat
  function handleNewChat() {
    setConversationId(null);
    setMessages([]);
    setError("");
  }

  // Opens an old chat
  async function handleOpenChat(id: number) {
    try {
      setError("");
      setMessages(await api.getMessages(id));
      setConversationId(id);
    } catch (error) {
      showError(error);
    }
  }

  // Asks for a new title and saves it
  async function handleRenameChat(conversation: Conversation) {
    const title = prompt("New title", conversation.title);
    if (!title) {
      return;
    }

    try {
      await api.renameConversation(conversation.id, title);
      setConversations(await api.getConversations());
    } catch (error) {
      showError(error);
    }
  }

  // Deletes a chat after asking the user
  async function handleDeleteChat(id: number) {
    if (!confirm("Do you want to delete this chat?")) {
      return;
    }

    try {
      await api.deleteConversation(id);
      setConversations(await api.getConversations());
      if (id === conversationId) {
        handleNewChat();
      }
    } catch (error) {
      showError(error);
    }
  }

  // Uploads the PDF and selects it for the next question
  async function handleUpload(file: File) {
    setError("");
    setUploading(true);
    try {
      const pdf = await api.uploadPdf(file);
      setPdfFiles(await api.getPdfFiles());
      setSearchIn(String(pdf.id));
    } catch (error) {
      showError(error);
    }
    setUploading(false);
  }

  // Deletes a PDF after asking the user
  async function handleDeletePdf(id: number) {
    if (!confirm("Do you want to delete this document?")) {
      return;
    }

    try {
      await api.deletePdf(id);
      setPdfFiles(await api.getPdfFiles());
      if (searchIn === String(id)) {
        setSearchIn("none");
      }
    } catch (error) {
      showError(error);
    }
  }

  return (
    <div className="flex h-dvh flex-col md:flex-row">
      {/* Chats cannot be changed while an answer is loading */}
      <aside
        inert={loading}
        className="flex max-h-60 flex-col gap-6 overflow-y-auto border-slate-300 bg-white p-4 max-md:border-b md:max-h-none md:w-72 md:border-r"
      >
        <h1 className="text-2xl font-bold text-blue-900">IntelliKnow</h1>
        <ChatList
          conversations={conversations}
          selectedId={conversationId}
          onOpen={handleOpenChat}
          onNew={handleNewChat}
          onRename={handleRenameChat}
          onDelete={handleDeleteChat}
        />
        <PdfList pdfFiles={pdfFiles} uploading={uploading} onUpload={handleUpload} onDelete={handleDeletePdf} />
        <UsageList usageTotals={usageTotals} />
      </aside>

      <main className="flex min-h-0 min-w-0 flex-1 flex-col">
        <MessageList messages={messages} loading={loading} />
        {error && (
          <p role="alert" className="bg-red-100 px-4 py-2 text-sm text-red-800">
            {error}
          </p>
        )}
        <ChatForm
          providers={providers}
          provider={provider}
          onProviderChange={setProvider}
          pdfFiles={pdfFiles}
          searchIn={searchIn}
          onSearchInChange={setSearchIn}
          loading={loading}
          onSend={handleSend}
        />
      </main>
    </div>
  );
}
