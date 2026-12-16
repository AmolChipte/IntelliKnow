import { formatProvider } from "@/lib/format";
import { UsageTotal } from "@/types";

type Props = {
  usageTotals: UsageTotal[];
};

// Shows the total tokens used by each AI provider
export default function UsageList({ usageTotals }: Props) {
  return (
    <section>
      <h2 className="mb-3 font-semibold">Token usage</h2>

      {usageTotals.length === 0 && <p className="text-sm text-muted">No tokens used yet.</p>}

      <ul className="divide-y divide-line">
        {usageTotals.map((usage) => (
          <li key={usage.provider} className="py-3">
            <span className="text-sm">{formatProvider(usage.provider)}</span>
            <span className="block text-2xl font-semibold">
              {(usage.inputTokens + usage.outputTokens).toLocaleString()}
            </span>
            <span className="text-xs text-muted">
              {usage.inputTokens.toLocaleString()} input, {usage.outputTokens.toLocaleString()} output,{" "}
              {usage.answers} {usage.answers === 1 ? "answer" : "answers"}
            </span>
          </li>
        ))}
      </ul>
    </section>
  );
}
