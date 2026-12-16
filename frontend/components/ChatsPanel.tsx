import { useParams, useRouter } from "next/navigation";
import { useState } from "react";
import ChatList from "@/components/ChatList";
import { useApp } from "@/context/AppContext";
import { useToast } from "@/context/ToastContext";
import { getErrorMessage } from "@/lib/format";
import * as api from "@/services/api";
import { Conversation } from "@/types";

export default function ChatsPanel({ conversations }: { conversations: Conversation[] }) {
  const router = useRouter();
  const params = useParams<{ id?: string }>();
  const { setPanel } = useApp();
  const showToast = useToast();
  const [search, setSearch] = useState("");

  const selectedId = params.id ? Number(params.id) : null;
  const foundConversations = conversations.filter((conversation) =>
    conversation.title.toLowerCase().includes(search.trim().toLowerCase()),
  );

  // On a phone the panel covers the chat, so close it after a chat is opened
  function handleOpen() {
    if (window.matchMedia("(max-width: 767px)").matches) {
      setPanel(null);
    }
  }

  async function handleRename(conversation: Conversation) {
    const title = prompt("New title", conversation.title);
    if (!title) {
      return;
    }

    try {
      await api.renameConversation(conversation.id, title);
      showToast("Chat renamed.");
      // Asks the server for the lists again, without reloading the page
      router.refresh();
    } catch (error) {
      showToast(getErrorMessage(error), "error");
    }
  }

  async function handleDelete(id: number) {
    if (!confirm("Do you want to delete this chat?")) {
      return;
    }

    try {
      await api.deleteConversation(id);
      showToast("Chat deleted.");
      if (id === selectedId) {
        router.push("/");
      }
      router.refresh();
    } catch (error) {
      showToast(getErrorMessage(error), "error");
    }
  }

  return (
    <section>
      <h2 className="mb-3 font-semibold">Chats</h2>
      <input
        type="search"
        value={search}
        onChange={(event) => setSearch(event.target.value)}
        placeholder="Search chats"
        aria-label="Search chats"
        className="mb-3 w-full rounded-lg border border-line bg-white px-3 py-2 text-sm placeholder:text-muted"
      />
      <ChatList
        conversations={foundConversations}
        emptyText={search.trim() ? "No chats found." : "No chats yet."}
        selectedId={selectedId}
        onOpen={handleOpen}
        onRename={handleRename}
        onDelete={handleDelete}
      />
    </section>
  );
}
