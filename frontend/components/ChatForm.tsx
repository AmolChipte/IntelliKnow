import { SendHorizontal } from "lucide-react";
import { FormEvent, KeyboardEvent, useState } from "react";
import { formatProvider } from "@/lib/format";
import { PdfFile, Provider } from "@/types";

type Props = {
  providers: Provider[];
  provider: string;
  onProviderChange: (provider: string) => void;
  pdfFiles: PdfFile[];
  searchIn: string;
  onSearchInChange: (searchIn: string) => void;
  loading: boolean;
  onSend: (text: string) => Promise<boolean>;
};

const selectStyle = "max-w-44 truncate rounded-md bg-canvas px-2 py-1.5 text-sm";

export default function ChatForm(props: Props) {
  const [text, setText] = useState("");
  const selected = props.providers.find((provider) => provider.name === props.provider);

  async function send() {
    if (text.trim() === "" || props.loading) {
      return;
    }

    setText("");
    const sent = await props.onSend(text);
    if (!sent) {
      setText(text);
    }
  }

  function handleSubmit(event: FormEvent) {
    event.preventDefault();
    send();
  }

  // Enter sends the question and Shift + Enter adds a new line.
  // isComposing is true while typing Hindi, Marathi and other languages with a keyboard tool
  function handleKeyDown(event: KeyboardEvent) {
    if (event.key === "Enter" && !event.shiftKey && !event.nativeEvent.isComposing) {
      event.preventDefault();
      send();
    }
  }

  return (
    <form onSubmit={handleSubmit} className="px-4 pt-2 pb-4">
      <div className="mx-auto max-w-3xl rounded-xl border border-slate-400 bg-white p-3 has-[textarea:focus]:border-accent">
        <textarea
          value={text}
          onChange={(event) => setText(event.target.value)}
          onKeyDown={handleKeyDown}
          rows={2}
          placeholder={props.searchIn === "none" ? "Ask anything" : "Ask about your documents"}
          aria-label="Your question"
          className="w-full resize-none outline-none placeholder:text-muted"
        />

        <div className="mt-2 flex flex-wrap items-center gap-2">
          <select
            value={props.searchIn}
            onChange={(event) => props.onSearchInChange(event.target.value)}
            aria-label="Answer from"
            className={selectStyle}
          >
            <option value="none">No documents</option>
            <option value="all">All documents</option>
            {props.pdfFiles.map((pdf) => (
              <option key={pdf.id} value={pdf.id}>
                {pdf.name}
              </option>
            ))}
          </select>

          <select
            value={props.provider}
            onChange={(event) => props.onProviderChange(event.target.value)}
            aria-label="AI provider"
            className={selectStyle}
          >
            {props.providers.map((provider) => (
              <option key={provider.name} value={provider.name} disabled={!provider.ready}>
                {formatProvider(provider.name)}
                {!provider.ready && " (add API key)"}
              </option>
            ))}
          </select>
          <span title="Model set in the .env file" className="text-sm text-muted">
            {selected?.model}
          </span>

          <button
            disabled={props.loading}
            aria-label="Send"
            className="ml-auto rounded-lg bg-accent p-2 text-white hover:bg-accent-dark disabled:opacity-50"
          >
            <SendHorizontal size={20} />
          </button>
        </div>
      </div>
    </form>
  );
}
