"use client";

import { useRouter } from "next/navigation";
import { useState, useTransition } from "react";
import ChatForm from "@/components/ChatForm";
import MessageList from "@/components/MessageList";
import Welcome from "@/components/Welcome";
import { useApp } from "@/context/AppContext";
import { getErrorMessage } from "@/lib/format";
import * as api from "@/services/api";
import { Message, PdfFile, Provider } from "@/types";

type Props = {
  // null for a new chat
  conversationId: number | null;
  title: string;
  messages: Message[];
  providers: Provider[];
  pdfFiles: PdfFile[];
};

export default function ChatWorkspace({ conversationId, title, messages, providers, pdfFiles }: Props) {
  const router = useRouter();
  const { provider, setProvider, searchIn, setSearchIn, answering, setAnswering } = useApp();
  // The question is shown immediately, before the backend saves it
  const [question, setQuestion] = useState("");
  const [error, setError] = useState("");
  const [updating, startTransition] = useTransition();

  const shownMessages = question ? [...messages, { role: "user", content: question, sources: "" }] : messages;

  // Returns false if it fails, so the form can give the question back to the user
  async function handleSend(text: string) {
    setError("");
    setQuestion(text);
    setAnswering(true);

    try {
      const result = await api.sendMessage({
        message: text,
        provider,
        conversationId,
        useDocuments: searchIn !== "none",
        // "none" and "all" are not numbers, so they become null
        documentId: Number(searchIn) || null,
      });

      // The transition keeps the question on the screen until the saved messages arrive from the server
      startTransition(() => {
        if (conversationId === null) {
          router.push(`/chat/${result.conversationId}`);
        }
        router.refresh();
        setQuestion("");
      });
      return true;
    } catch (error) {
      setError(getErrorMessage(error));
      setQuestion("");
      return false;
    } finally {
      setAnswering(false);
    }
  }

  return (
    <>
      {shownMessages.length === 0 ? (
        <Welcome />
      ) : (
        <>
          <header className="flex h-14 shrink-0 items-center border-b border-line px-4">
            <h1 title={title} className="truncate font-semibold">
              {title}
            </h1>
          </header>
          <MessageList messages={shownMessages} pdfFiles={pdfFiles} loading={answering || updating} />
        </>
      )}
      {error && (
        <p role="alert" className="mx-4 mb-3 rounded-lg bg-red-50 px-4 py-3 text-sm text-red-800 md:mx-auto md:w-full md:max-w-3xl">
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
        loading={answering || updating}
        onSend={handleSend}
      />
    </>
  );
}
