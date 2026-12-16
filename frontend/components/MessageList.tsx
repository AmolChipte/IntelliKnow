import { useEffect, useRef } from "react";
import { Message } from "@/types";

type Props = {
  messages: Message[];
  loading: boolean;
};

// Shows the questions and answers of the open chat
export default function MessageList({ messages, loading }: Props) {
  const bottomElement = useRef<HTMLDivElement>(null);

  // Scroll down when a new message comes
  useEffect(() => {
    bottomElement.current?.scrollIntoView();
  }, [messages, loading]);

  return (
    <div className="flex-1 overflow-y-auto p-4">
      {messages.length === 0 && (
        <p className="mt-20 text-center text-slate-600">
          Ask anything, or upload a PDF and ask questions about it.
        </p>
      )}

      {messages.map((message, index) => (
        <div
          key={index}
          className={
            "mb-3 w-fit max-w-[85%] rounded-lg px-4 py-2 " +
            (message.role === "user" ? "ml-auto bg-blue-900 text-white" : "bg-white shadow-sm")
          }
        >
          <p className="wrap-break-word whitespace-pre-wrap">{message.content}</p>
          {message.sources && (
            <div className="mt-2 border-t border-slate-200 pt-2 text-xs whitespace-pre-wrap text-slate-600">
              <b>Sources</b>
              <br />
              {message.sources}
            </div>
          )}
          {message.inputTokens != null && message.outputTokens != null && (
            <p className="mt-2 text-xs text-slate-600">
              Tokens: {message.inputTokens.toLocaleString()} input, {message.outputTokens.toLocaleString()} output
            </p>
          )}
        </div>
      ))}

      {loading && <p className="text-sm text-slate-600">Thinking...</p>}
      <div ref={bottomElement} />
    </div>
  );
}
