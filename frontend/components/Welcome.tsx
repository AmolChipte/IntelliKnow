import { Upload } from "lucide-react";
import { useApp } from "@/context/AppContext";

export default function Welcome() {
  const { setPanel } = useApp();

  return (
    <div className="flex min-h-0 flex-1 flex-col items-center justify-center gap-4 overflow-y-auto p-6 text-center">
      <h1 className="text-3xl font-semibold text-balance">Ask your documents</h1>
      <p className="max-w-md text-muted">
        Upload a PDF and ask a question about it. The answer shows the pages it used, so you can open and check them.
      </p>
      <button
        onClick={() => setPanel("documents")}
        className="flex items-center gap-2 rounded-lg border border-line px-4 py-2 font-medium hover:bg-canvas"
      >
        <Upload size={18} className="text-accent" />
        Choose a document
      </button>
    </div>
  );
}
