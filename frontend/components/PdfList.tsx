import { ChangeEvent } from "react";
import { getPdfLink } from "@/services/api";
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
      <h2 className="mb-2 font-semibold">Documents</h2>

      <label className="mb-2 block cursor-pointer rounded border border-dashed border-blue-900 p-2 text-center text-sm focus-within:outline-2 hover:bg-blue-50">
        {uploading ? "Reading PDF..." : "Upload PDF"}
        <input type="file" accept=".pdf" onChange={handleFile} disabled={uploading} className="sr-only" />
      </label>

      {pdfFiles.length === 0 && <p className="text-sm text-slate-600">No documents yet.</p>}

      <ul>
        {pdfFiles.map((pdf) => (
          <li key={pdf.id} className="rounded px-2 py-1 hover:bg-slate-100">
            <a
              href={getPdfLink(pdf.id)}
              target="_blank"
              rel="noreferrer"
              title={pdf.name}
              className="block truncate text-sm hover:underline"
            >
              {pdf.name}
            </a>
            <span className="mr-3 text-xs text-slate-600">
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
