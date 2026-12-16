import { MouseEvent, ReactNode } from "react";
import { useApp } from "@/context/AppContext";
import { getPdfLink } from "@/services/api";
import { PdfFile } from "@/types";

type Props = {
  file: PdfFile;
  page: number;
  title?: string;
  className: string;
  children: ReactNode;
};

// Opens the PDF next to the chat. On a small screen it is a normal link to a new tab
export default function PdfLink({ file, page, title, className, children }: Props) {
  const { showPdf } = useApp();

  function handleClick(event: MouseEvent) {
    const newTabClick = event.ctrlKey || event.metaKey || event.shiftKey;
    if (!newTabClick && window.matchMedia("(min-width: 1024px)").matches) {
      event.preventDefault();
      showPdf(file, page);
    }
  }

  return (
    <a
      href={getPdfLink(file.id, page)}
      target="_blank"
      rel="noreferrer"
      title={title}
      onClick={handleClick}
      className={className}
    >
      {children}
    </a>
  );
}
