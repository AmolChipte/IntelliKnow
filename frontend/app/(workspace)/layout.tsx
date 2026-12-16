import { ReactNode } from "react";
import AppShell from "@/components/AppShell";
import { AppProvider } from "@/context/AppContext";
import { ToastProvider } from "@/context/ToastContext";
import { getConversations, getPdfFiles, getUsageTotals } from "@/services/serverApi";

// Server Component: loads the sidebar data before the page is sent to the browser
export default async function WorkspaceLayout({ children }: { children: ReactNode }) {
  const [conversations, pdfFiles, usageTotals] = await Promise.all([
    getConversations(),
    getPdfFiles(),
    getUsageTotals(),
  ]);

  return (
    <ToastProvider>
      <AppProvider>
        <AppShell conversations={conversations} pdfFiles={pdfFiles} usageTotals={usageTotals}>
          {children}
        </AppShell>
      </AppProvider>
    </ToastProvider>
  );
}
