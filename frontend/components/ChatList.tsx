import { Conversation } from "@/types";

type Props = {
  conversations: Conversation[];
  selectedId: number | null;
  onOpen: (id: number) => void;
  onNew: () => void;
  onRename: (conversation: Conversation) => void;
  onDelete: (id: number) => void;
};

// Shows the old chats in the sidebar
export default function ChatList({ conversations, selectedId, onOpen, onNew, onRename, onDelete }: Props) {
  return (
    <section>
      <div className="mb-2 flex items-center justify-between">
        <h2 className="font-semibold">Chats</h2>
        <button onClick={onNew} className="rounded bg-blue-900 px-3 py-1 text-sm text-white hover:bg-blue-800">
          New chat
        </button>
      </div>

      {conversations.length === 0 && <p className="text-sm text-slate-600">No chats yet.</p>}

      <ul>
        {conversations.map((conversation) => (
          <li
            key={conversation.id}
            className={"rounded px-2 py-1 " + (conversation.id === selectedId ? "bg-blue-100" : "hover:bg-slate-100")}
          >
            <button
              onClick={() => onOpen(conversation.id)}
              title={conversation.title}
              className="block w-full truncate text-left text-sm"
            >
              {conversation.title}
            </button>
            <button onClick={() => onRename(conversation)} className="mr-3 text-xs text-blue-800 hover:underline">
              Rename
            </button>
            <button onClick={() => onDelete(conversation.id)} className="text-xs text-red-700 hover:underline">
              Delete
            </button>
          </li>
        ))}
      </ul>
    </section>
  );
}
