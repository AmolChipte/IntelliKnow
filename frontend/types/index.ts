export type Provider = {
  name: string;
  model: string;
  ready: boolean;
};

export type Conversation = {
  id: number;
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
  id: number;
  name: string;
  size: number;
  pages: number;
};

export type ChatRequest = {
  message: string;
  provider: string;
  conversationId: number | null;
  useDocuments: boolean;
  documentId: number | null;
};

export type ChatAnswer = {
  conversationId: number;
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
