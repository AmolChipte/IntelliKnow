import { ChartColumn, FileSearch, Files, LucideIcon, MessageSquare, SquarePen } from "lucide-react";
import Link from "next/link";
import { Panel, useApp } from "@/context/AppContext";

const panels: { name: Panel; label: string; icon: LucideIcon }[] = [
  { name: "chats", label: "Chats", icon: MessageSquare },
  { name: "documents", label: "Documents", icon: Files },
  { name: "usage", label: "Usage", icon: ChartColumn },
];

const itemStyle = "flex w-18 flex-col items-center gap-1 rounded-lg py-2 text-[11px] ";

export default function MenuBar({ locked }: { locked: boolean }) {
  const { panel, setPanel } = useApp();

  return (
    <nav
      inert={locked}
      aria-label="Main menu"
      className="flex items-center gap-1 border-b border-line bg-white px-2 py-1 max-md:justify-between md:w-22 md:flex-col md:border-r md:border-b-0 md:py-4"
    >
      <FileSearch aria-label="IntelliKnow" size={28} className="m-2 shrink-0 text-accent md:mb-5" />

      <Link href="/" onClick={() => setPanel(null)} className={itemStyle + "text-muted hover:bg-canvas"}>
        <SquarePen size={20} />
        New chat
      </Link>

      {panels.map(({ name, label, icon: Icon }) => (
        <button
          key={name}
          onClick={() => setPanel(panel === name ? null : name)}
          aria-expanded={panel === name}
          className={
            itemStyle + (panel === name ? "bg-accent-soft text-accent-dark" : "text-muted hover:bg-canvas")
          }
        >
          <Icon size={20} />
          {label}
        </button>
      ))}
    </nav>
  );
}
