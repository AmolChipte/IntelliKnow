import Link from "next/link";
import { ReactNode } from "react";

type Props = {
  title: string;
  text: string;
  // Replaces the default "Start a new chat" link
  action?: ReactNode;
};

export default function StatusPage({ title, text, action }: Props) {
  return (
    <div className="flex min-h-full flex-1 flex-col items-center justify-center gap-4 p-6 text-center">
      <h1 className="text-2xl font-semibold">{title}</h1>
      <p className="max-w-md text-muted">{text}</p>
      {action || (
        <Link href="/" className="rounded-lg bg-accent px-4 py-2 font-medium text-white hover:bg-accent-dark">
          Start a new chat
        </Link>
      )}
    </div>
  );
}
