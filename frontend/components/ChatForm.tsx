import { FormEvent, useState } from "react";
import { PdfFile, Provider } from "@/types";

type Props = {
  providers: Provider[];
  provider: string;
  onProviderChange: (provider: string) => void;
  pdfFiles: PdfFile[];
  searchIn: string;
  onSearchInChange: (searchIn: string) => void;
  loading: boolean;
  onSend: (text: string) => void;
};

// Input box with the AI provider and document dropdowns
export default function ChatForm(props: Props) {
  const [text, setText] = useState("");

  // Sends the message and clears the input box
  function handleSubmit(event: FormEvent) {
    event.preventDefault();
    if (text.trim() === "" || props.loading) {
      return;
    }
    props.onSend(text);
    setText("");
  }

  return (
    <form onSubmit={handleSubmit} className="border-t border-slate-300 bg-white p-4">
      <div className="mb-3 flex flex-wrap gap-4 text-sm">
        <label>
          AI model{" "}
          <select
            value={props.provider}
            onChange={(event) => props.onProviderChange(event.target.value)}
            className="rounded border border-slate-300 p-1"
          >
            {props.providers.map((provider) => (
              <option key={provider.name} value={provider.name} disabled={!provider.ready}>
                {provider.name} ({provider.ready ? provider.model : "add API key"})
              </option>
            ))}
          </select>
        </label>

        <label>
          Answer from{" "}
          <select
            value={props.searchIn}
            onChange={(event) => props.onSearchInChange(event.target.value)}
            className="max-w-60 rounded border border-slate-300 p-1"
          >
            <option value="none">AI only</option>
            <option value="all">All documents</option>
            {props.pdfFiles.map((pdf) => (
              <option key={pdf.id} value={pdf.id}>
                {pdf.name}
              </option>
            ))}
          </select>
        </label>
      </div>

      <div className="flex gap-2">
        <input
          value={text}
          onChange={(event) => setText(event.target.value)}
          placeholder="Type your question"
          aria-label="Your question"
          className="min-w-0 flex-1 rounded border border-slate-300 px-3 py-2"
        />
        <button
          disabled={props.loading}
          className="rounded bg-blue-900 px-5 py-2 text-white hover:bg-blue-800 disabled:opacity-50"
        >
          Send
        </button>
      </div>
    </form>
  );
}
