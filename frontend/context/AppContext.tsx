"use client";

import { createContext, ReactNode, useContext, useState } from "react";
import { PdfFile } from "@/types";

export type Panel = "chats" | "documents" | "usage";

type OpenPdf = {
  file: PdfFile;
  page: number;
};

type AppContextValue = {
  provider: string;
  setProvider: (provider: string) => void;
  searchIn: string;
  setSearchIn: (searchIn: string) => void;
  answering: boolean;
  setAnswering: (answering: boolean) => void;
  panel: Panel | null;
  setPanel: (panel: Panel | null) => void;
  openPdf: OpenPdf | null;
  showPdf: (file: PdfFile, page: number) => void;
  closePdf: () => void;
};

const AppContext = createContext<AppContextValue | null>(null);

// The menu, the chat and the PDF viewer share these values, and they must stay the same when the page changes
export function AppProvider({ children }: { children: ReactNode }) {
  const [provider, setProvider] = useState("ollama");
  // "none", "all" or the id of one PDF
  const [searchIn, setSearchIn] = useState("none");
  const [answering, setAnswering] = useState(false);
  const [panel, setPanel] = useState<Panel | null>(null);
  const [openPdf, setOpenPdf] = useState<OpenPdf | null>(null);

  // Closes the side panel, so the chat and the PDF both have enough space
  function showPdf(file: PdfFile, page: number) {
    setPanel(null);
    setOpenPdf({ file, page });
  }

  function closePdf() {
    setOpenPdf(null);
  }

  return (
    <AppContext
      value={{
        provider,
        setProvider,
        searchIn,
        setSearchIn,
        answering,
        setAnswering,
        panel,
        setPanel,
        openPdf,
        showPdf,
        closePdf,
      }}
    >
      {children}
    </AppContext>
  );
}

export function useApp() {
  const value = useContext(AppContext);
  if (!value) {
    throw new Error("useApp must be used inside AppProvider");
  }
  return value;
}
