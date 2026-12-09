interface StatusBadgeProps {
  label: string;
  tone: 'success' | 'warning' | 'error' | 'neutral';
}

const toneClasses: Record<StatusBadgeProps['tone'], string> = {
  success: 'bg-emerald-50 text-emerald-700 border-emerald-200',
  warning: 'bg-amber-50 text-amber-700 border-amber-200',
  error: 'bg-rose-50 text-rose-700 border-rose-200',
  neutral: 'bg-shopzy-lavender text-shopzy-purple border-shopzy-border',
};

export function StatusBadge({ label, tone }: StatusBadgeProps) {
  return (
    <span
      className={`inline-flex items-center rounded-full border px-2.5 py-0.5 text-xs font-semibold ${toneClasses[tone]}`}
    >
      {label}
    </span>
  );
}
