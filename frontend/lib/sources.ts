import { PdfFile } from "@/types";

export type Source = {
  label: string;
  page: number;
  // undefined when the PDF was deleted
  pdf?: PdfFile;
};

// The backend sends one source per line, for example "notes.pdf, page 3"
export function parseSources(sources: string, pdfFiles: PdfFile[]): Source[] {
  return sources
    .split("\n")
    .filter((line) => line.includes(", page "))
    .map((line) => {
      // The file name can also have ", page " in it, so split at the last one
      const position = line.lastIndexOf(", page ");
      const name = line.slice(0, position);
      return {
        label: line,
        page: Number(line.slice(position + ", page ".length)),
        pdf: pdfFiles.find((file) => file.name === name),
      };
    });
}
