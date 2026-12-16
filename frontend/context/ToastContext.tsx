"use client";

import { createContext, ReactNode, useCallback, useContext, useState } from "react";

type Toast = {
  id: number;
  text: string;
  type: "success" | "error";
};

type ShowToast = (text: string, type?: Toast["type"]) => void;

const ToastContext = createContext<ShowToast | null>(null);

export function ToastProvider({ children }: { children: ReactNode }) {
  const [toasts, setToasts] = useState<Toast[]>([]);

  // useCallback keeps the same function, so a new toast does not re-render every component that uses it
  const showToast = useCallback<ShowToast>((text, type = "success") => {
    const id = Date.now() + Math.random();
    setToasts((current) => [...current, { id, text, type }]);
    setTimeout(() => {
      setToasts((current) => current.filter((toast) => toast.id !== id));
    }, 5000);
  }, []);

  return (
    <ToastContext value={showToast}>
      {children}
      <div aria-live="polite" className="fixed top-4 right-4 z-50 flex w-80 max-w-[calc(100vw-2rem)] flex-col gap-2">
        {toasts.map((toast) => (
          <p
            key={toast.id}
            className={
              "rounded-lg border-l-4 bg-white px-4 py-3 text-sm shadow-lg " +
              (toast.type === "error" ? "border-red-600" : "border-green-600")
            }
          >
            {toast.text}
          </p>
        ))}
      </div>
    </ToastContext>
  );
}

export function useToast() {
  const showToast = useContext(ToastContext);
  if (!showToast) {
    throw new Error("useToast must be used inside ToastProvider");
  }
  return showToast;
}
