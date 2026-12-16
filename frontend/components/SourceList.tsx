import { FileText } from "lucide-react";
import PdfLink from "@/components/PdfLink";
import { parseSources } from "@/lib/sources";
import { PdfFile } from "@/types";

type Props = {
  sources: string;
  pdfFiles: PdfFile[];
};

const style = "flex max-w-full items-center gap-1.5 rounded-md px-2 py-1 text-xs ";

export default function SourceList({ sources, pdfFiles }: Props) {
  return (
    <ul aria-label="Sources" className="mt-3 flex flex-wrap gap-2">
      {parseSources(sources, pdfFiles).map(({ label, page, pdf }) => (
        <li key={label} className="max-w-full">
          {pdf ? (
            <PdfLink
              file={pdf}
              page={page}
              title={label}
              className={style + "bg-accent-soft text-accent-dark hover:underline"}
            >
              <FileText size={14} className="shrink-0" />
              <span className="truncate">{label}</span>
            </PdfLink>
          ) : (
            <span title="This document was deleted" className={style + "bg-canvas text-muted"}>
              <FileText size={14} className="shrink-0" />
              <span className="truncate">{label}</span>
            </span>
          )}
        </li>
      ))}
    </ul>
  );
}
