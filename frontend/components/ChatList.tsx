import { Pencil, Trash2 } from "lucide-react";
import Link from "next/link";
import { Conversation } from "@/types";

type Props = {
  conversations: Conversation[];
  emptyText: string;
  selectedId: number | null;
  onOpen: () => void;
  onRename: (conversation: Conversation) => void;
  onDelete: (id: number) => void;
};

export default function ChatList({ conversations, emptyText, selectedId, onOpen, onRename, onDelete }: Props) {
  return (
    <>
      {conversations.length === 0 && <p className="text-sm text-muted">{emptyText}</p>}

      <ul className="flex flex-col gap-0.5">
        {conversations.map((conversation) => (
          <li
            key={conversation.id}
            className={
              "flex items-center rounded-lg pr-1 " +
              (conversation.id === selectedId ? "bg-white font-medium" : "hover:bg-white")
            }
          >
            <Link
              href={`/chat/${conversation.id}`}
              onClick={onOpen}
              title={conversation.title}
              aria-current={conversation.id === selectedId ? "page" : undefined}
              className="min-w-0 flex-1 truncate px-2 py-2 text-sm"
            >
              {conversation.title}
            </Link>
            <button
              onClick={() => onRename(conversation)}
              aria-label={"Rename " + conversation.title}
              title="Rename"
              className="p-1.5 text-muted hover:text-ink"
            >
              <Pencil size={14} />
            </button>
            <button
              onClick={() => onDelete(conversation.id)}
              aria-label={"Delete " + conversation.title}
              title="Delete"
              className="p-1.5 text-muted hover:text-red-700"
            >
              <Trash2 size={14} />
            </button>
          </li>
        ))}
      </ul>
    </>
  );
}
