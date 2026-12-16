import ChatWorkspace from "@/components/ChatWorkspace";
import { getPdfFiles, getProviders } from "@/services/serverApi";

export default async function NewChatPage() {
  const [providers, pdfFiles] = await Promise.all([getProviders(), getPdfFiles()]);

  return (
    <ChatWorkspace conversationId={null} title="New chat" messages={[]} providers={providers} pdfFiles={pdfFiles} />
  );
}
