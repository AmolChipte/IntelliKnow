import { UsageTotal } from "@/types";

type Props = {
  usageTotals: UsageTotal[];
};

// Shows the total tokens used by each AI provider
export default function UsageList({ usageTotals }: Props) {
  return (
    <section>
      <h2 className="mb-2 font-semibold">Token usage</h2>

      {usageTotals.length === 0 && <p className="text-sm text-slate-600">No tokens used yet.</p>}

      <ul>
        {usageTotals.map((usage) => (
          <li key={usage.provider} className="px-2 py-1 text-sm">
            {usage.provider}: {(usage.inputTokens + usage.outputTokens).toLocaleString()} tokens
            <span className="block text-xs text-slate-600">
              {usage.inputTokens.toLocaleString()} input, {usage.outputTokens.toLocaleString()} output,{" "}
              {usage.answers} {usage.answers === 1 ? "answer" : "answers"}
            </span>
          </li>
        ))}
      </ul>
    </section>
  );
}
