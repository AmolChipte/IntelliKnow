export type Provider = {
  name: string;
  model: string;
  ready: boolean;
};

export type Conversation = {
  id: string;
  title: string;
};

export type Message = {
  role: string;
  content: string;
  sources: string;
  inputTokens?: number | null;
  outputTokens?: number | null;
};

export type PdfFile = {
  id: string;
  name: string;
  size: number;
  pages: number;
};

export type ChatRequest = {
  message: string;
  provider: string;
  conversationId: string | null;
  useDocuments: boolean;
  documentId: string | null;
};

export type ChatAnswer = {
  conversationId: string;
  answer: string;
  sources: string;
  inputTokens: number;
  outputTokens: number;
};

export type UsageTotal = {
  provider: string;
  answers: number;
  inputTokens: number;
  outputTokens: number;
};
