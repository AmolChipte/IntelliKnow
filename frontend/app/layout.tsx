import type { Metadata } from "next";
import "./globals.css";

export const metadata: Metadata = {
  title: { default: "IntelliKnow", template: "%s | IntelliKnow" },
  description: "Chat with AI and ask questions about your PDF documents",
};

// Common HTML for every page
export default function RootLayout({ children }: { children: React.ReactNode }) {
  return (
    <html lang="en">
      <body>{children}</body>
    </html>
  );
}
