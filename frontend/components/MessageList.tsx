import { useEffect, useRef } from "react";
import SourceList from "@/components/SourceList";
import { Message, PdfFile } from "@/types";

type Props = {
  messages: Message[];
  pdfFiles: PdfFile[];
  loading: boolean;
};

export default function MessageList({ messages, pdfFiles, loading }: Props) {
  const bottomElement = useRef<HTMLDivElement>(null);

  // Scroll down when a new message comes
  useEffect(() => {
    bottomElement.current?.scrollIntoView();
  }, [messages, loading]);

  return (
    <div className="min-h-0 flex-1 overflow-y-auto px-4">
      <div className="mx-auto max-w-3xl py-6">
        {messages.map((message, index) =>
          message.role === "user" ? (
            <h3
              key={index}
              className="mt-8 border-t border-line pt-8 text-lg font-semibold wrap-break-word whitespace-pre-wrap first:mt-0 first:border-0 first:pt-0"
            >
              {message.content}
            </h3>
          ) : (
            <div key={index} className="mt-3">
              <p className="leading-relaxed wrap-break-word whitespace-pre-wrap">{message.content}</p>
              {message.sources && <SourceList sources={message.sources} pdfFiles={pdfFiles} />}
              {message.inputTokens != null && message.outputTokens != null && (
                <p className="mt-3 text-xs text-muted">
                  Tokens: {message.inputTokens.toLocaleString()} input, {message.outputTokens.toLocaleString()} output
                </p>
              )}
            </div>
          ),
        )}

        {loading && (
          <p role="status" className="mt-3 animate-pulse text-muted">
            Thinking...
          </p>
        )}
        <div ref={bottomElement} />
      </div>
    </div>
  );
}
