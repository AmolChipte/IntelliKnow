"use client";

import { useRouter } from "next/navigation";
import { startTransition } from "react";
import StatusPage from "@/components/StatusPage";

// Shown when the server cannot load a page, mostly because the backend is not running
export default function ErrorPage({ reset }: { error: Error; reset: () => void }) {
  const router = useRouter();

  function retry() {
    // refresh() loads the data again and reset() removes this error page
    startTransition(() => {
      router.refresh();
      reset();
    });
  }

  return (
    <main className="flex h-dvh">
      <StatusPage
        title="Could not load IntelliKnow"
        text="Check that the backend and database are running. The backend can take a minute to start."
        action={
          <button onClick={retry} className="rounded-lg bg-accent px-4 py-2 font-medium text-white hover:bg-accent-dark">
            Try again
          </button>
        }
      />
    </main>
  );
}
