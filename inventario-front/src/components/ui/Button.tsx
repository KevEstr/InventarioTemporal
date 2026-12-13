import type { ButtonHTMLAttributes, ReactNode } from 'react';

type Variant = 'primary' | 'secondary' | 'outline' | 'ghost' | 'danger';
type Size = 'sm' | 'md' | 'lg';

interface ButtonProps extends ButtonHTMLAttributes<HTMLButtonElement> {
  variant?: Variant;
  size?: Size;
  loading?: boolean;
  children: ReactNode;
}

const variantClasses: Record<Variant, string> = {
  primary:
    'bg-udea-600 text-white hover:bg-udea-700 disabled:bg-udea-300 border border-transparent shadow-sm',
  secondary:
    'bg-udea-50 text-udea-800 hover:bg-udea-100 disabled:opacity-60 border border-udea-200',
  outline:
    'bg-white text-ink-700 hover:bg-ink-50 disabled:opacity-60 border border-ink-200',
  ghost:
    'bg-transparent text-ink-700 hover:bg-ink-100 disabled:opacity-60 border border-transparent',
  danger:
    'bg-white text-red-700 hover:bg-red-50 disabled:opacity-60 border border-red-200',
};

const sizeClasses: Record<Size, string> = {
  sm: 'px-4 py-2 text-base',
  md: 'px-5 py-2.5 text-base',
  lg: 'px-6 py-3 text-lg',
};

export function Button({
  variant = 'primary',
  size = 'md',
  loading = false,
  disabled,
  children,
  className = '',
  ...rest
}: ButtonProps) {
  return (
    <button
      {...rest}
      disabled={disabled || loading}
      className={`inline-flex items-center justify-center gap-2 rounded-lg font-semibold transition-colors disabled:cursor-not-allowed ${variantClasses[variant]} ${sizeClasses[size]} ${className}`}
    >
      {loading && (
        <span
          aria-hidden="true"
          className="h-5 w-5 animate-spin rounded-full border-2 border-current border-t-transparent"
        />
      )}
      {children}
    </button>
  );
}
