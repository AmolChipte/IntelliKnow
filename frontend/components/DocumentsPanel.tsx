import { useRouter } from "next/navigation";
import { useState } from "react";
import PdfList from "@/components/PdfList";
import { useApp } from "@/context/AppContext";
import { useToast } from "@/context/ToastContext";
import { getErrorMessage } from "@/lib/format";
import * as api from "@/services/api";
import { PdfFile } from "@/types";

export default function DocumentsPanel({ pdfFiles }: { pdfFiles: PdfFile[] }) {
  const router = useRouter();
  const { searchIn, setSearchIn, openPdf, showPdf, closePdf } = useApp();
  const showToast = useToast();
  const [uploading, setUploading] = useState(false);

  async function handleUpload(file: File) {
    setUploading(true);
    try {
      const pdf = await api.uploadPdf(file);
      // The next question will use the new PDF
      setSearchIn(String(pdf.id));
      showPdf(pdf, 1);
      showToast(`${pdf.name} is ready. Ask a question about it.`);
      router.refresh();
    } catch (error) {
      showToast(getErrorMessage(error), "error");
    }
    setUploading(false);
  }

  async function handleDelete(id: number) {
    if (!confirm("Do you want to delete this document?")) {
      return;
    }

    try {
      await api.deletePdf(id);
      if (searchIn === String(id)) {
        setSearchIn("none");
      }
      if (openPdf?.file.id === id) {
        closePdf();
      }
      showToast("Document deleted.");
      router.refresh();
    } catch (error) {
      showToast(getErrorMessage(error), "error");
    }
  }

  return <PdfList pdfFiles={pdfFiles} uploading={uploading} onUpload={handleUpload} onDelete={handleDelete} />;
}
