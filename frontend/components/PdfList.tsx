import { ChangeEvent } from "react";
import PdfLink from "@/components/PdfLink";
import { PdfFile } from "@/types";

type Props = {
  pdfFiles: PdfFile[];
  uploading: boolean;
  onUpload: (file: File) => void;
  onDelete: (id: number) => void;
};

// Shows the uploaded PDFs and the upload button
export default function PdfList({ pdfFiles, uploading, onUpload, onDelete }: Props) {
  // Runs when the user selects a file
  function handleFile(event: ChangeEvent<HTMLInputElement>) {
    const file = event.target.files?.[0];
    if (file) {
      onUpload(file);
    }
    // Clear the input so that the same file can be selected again
    event.target.value = "";
  }

  return (
    <section>
      <h2 className="mb-3 font-semibold">Documents</h2>

      <label className="mb-3 block cursor-pointer rounded-lg border border-dashed border-slate-400 bg-white p-4 text-center text-sm focus-within:outline-2 hover:border-accent">
        {uploading ? "Reading PDF..." : "Upload PDF"}
        <input type="file" accept=".pdf" onChange={handleFile} disabled={uploading} className="sr-only" />
      </label>

      {pdfFiles.length === 0 && <p className="text-sm text-muted">No documents yet.</p>}

      <ul>
        {pdfFiles.map((pdf) => (
          <li key={pdf.id} className="rounded-lg px-2 py-1 hover:bg-white">
            <PdfLink file={pdf} page={1} title={pdf.name} className="block truncate text-sm hover:underline">
              {pdf.name}
            </PdfLink>
            <span className="mr-3 text-xs text-muted">
              {pdf.pages} {pdf.pages === 1 ? "page" : "pages"}, {Math.ceil(pdf.size / 1024)} KB
            </span>
            <button onClick={() => onDelete(pdf.id)} className="text-xs text-red-700 hover:underline">
              Delete
            </button>
          </li>
        ))}
      </ul>
    </section>
  );
}
