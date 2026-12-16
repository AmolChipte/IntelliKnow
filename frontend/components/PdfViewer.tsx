import { ExternalLink, X } from "lucide-react";
import { useApp } from "@/context/AppContext";
import { getPdfLink } from "@/services/api";
import { PdfFile } from "@/types";

type Props = {
  file: PdfFile;
  page: number;
};

export default function PdfViewer({ file, page }: Props) {
  const { closePdf } = useApp();
  const link = getPdfLink(file.id, page);

  return (
    <section aria-label="Document" className="hidden w-[45%] shrink-0 flex-col border-l border-line bg-canvas lg:flex">
      <header className="flex h-14 items-center gap-3 px-4">
        <h2 title={file.name} className="min-w-0 truncate font-semibold">
          {file.name}
        </h2>
        <span className="shrink-0 text-sm text-muted">Page {page}</span>
        <a
          href={link}
          target="_blank"
          rel="noreferrer"
          aria-label="Open in a new tab"
          title="Open in a new tab"
          className="ml-auto p-1 text-muted hover:text-ink"
        >
          <ExternalLink size={18} />
        </a>
        <button onClick={closePdf} aria-label="Close document" title="Close" className="p-1 text-muted hover:text-ink">
          <X size={20} />
        </button>
      </header>
      {/* The browser does not jump to another page by itself, so key loads the viewer again for each page */}
      <iframe key={link} src={link} title={file.name} className="min-h-0 w-full flex-1 bg-white" />
    </section>
  );
}
