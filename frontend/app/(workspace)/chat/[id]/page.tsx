import type { Metadata } from "next";
import { notFound } from "next/navigation";
import ChatWorkspace from "@/components/ChatWorkspace";
import { ApiError } from "@/services/request";
import { getConversations, getMessages, getPdfFiles, getProviders } from "@/services/serverApi";

type Props = {
  params: Promise<{ id: string }>;
};

async function getTitle(id: number) {
  const conversations = await getConversations();
  return conversations.find((conversation) => conversation.id === id)?.title ?? "Chat";
}

// 400 comes when the id in the URL is not a valid number
async function loadMessages(id: number) {
  try {
    return await getMessages(id);
  } catch (error) {
    if (error instanceof ApiError && (error.status === 404 || error.status === 400)) {
      notFound();
    }
    throw error;
  }
}

// Shows the chat title in the browser tab
export async function generateMetadata({ params }: Props): Promise<Metadata> {
  return { title: await getTitle(Number((await params).id)) };
}

export default async function ChatPage({ params }: Props) {
  const id = Number((await params).id);
  const [messages, title, providers, pdfFiles] = await Promise.all([
    loadMessages(id),
    getTitle(id),
    getProviders(),
    getPdfFiles(),
  ]);

  // key makes a fresh workspace for each chat, so an error from one chat does not stay in another
  return (
    <ChatWorkspace
      key={id}
      conversationId={id}
      title={title}
      messages={messages}
      providers={providers}
      pdfFiles={pdfFiles}
    />
  );
}
