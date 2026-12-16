"use client";

import { ReactNode, useEffect } from "react";
import ChatsPanel from "@/components/ChatsPanel";
import DocumentsPanel from "@/components/DocumentsPanel";
import MenuBar from "@/components/MenuBar";
import PdfViewer from "@/components/PdfViewer";
import UsageList from "@/components/UsageList";
import { useApp } from "@/context/AppContext";
import { Conversation, PdfFile, UsageTotal } from "@/types";

type Props = {
  conversations: Conversation[];
  pdfFiles: PdfFile[];
  usageTotals: UsageTotal[];
  children: ReactNode;
};

// Menu, side panel, chat and PDF next to each other. On a phone the menu is on top and the panel covers the chat
export default function AppShell({ conversations, pdfFiles, usageTotals, children }: Props) {
  const { panel, setPanel, openPdf, answering } = useApp();

  // The Escape key closes the side panel
  useEffect(() => {
    function handleKeyDown(event: KeyboardEvent) {
      if (event.key === "Escape") {
        setPanel(null);
      }
    }

    window.addEventListener("keydown", handleKeyDown);
    return () => window.removeEventListener("keydown", handleKeyDown);
  }, [setPanel]);

  return (
    <div className="flex h-dvh flex-col md:flex-row">
      {/* Chats and documents cannot be changed while an answer is loading */}
      <MenuBar locked={answering} />

      {panel && (
        <aside
          inert={answering}
          className="flex-1 overflow-y-auto border-line bg-canvas p-4 md:w-72 md:flex-none md:border-r"
        >
          {panel === "chats" && <ChatsPanel conversations={conversations} />}
          {panel === "documents" && <DocumentsPanel pdfFiles={pdfFiles} />}
          {panel === "usage" && <UsageList usageTotals={usageTotals} />}
        </aside>
      )}

      <main className={(panel ? "hidden md:flex" : "flex") + " min-h-0 min-w-0 flex-1 flex-col bg-white"}>
        {children}
      </main>

      {openPdf && <PdfViewer file={openPdf.file} page={openPdf.page} />}
    </div>
  );
}
