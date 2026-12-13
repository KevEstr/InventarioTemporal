import type { InputHTMLAttributes, ReactNode, SelectHTMLAttributes } from 'react';

interface FieldWrapperProps {
  label: string;
  htmlFor: string;
  hint?: string;
  required?: boolean;
  children: ReactNode;
}

export function FieldWrapper({
  label,
  htmlFor,
  hint,
  required,
  children,
}: FieldWrapperProps) {
  return (
    <div className="flex flex-col gap-2">
      <label htmlFor={htmlFor} className="text-base font-semibold text-ink-700">
        {label}
        {required && <span className="ml-0.5 text-red-600">*</span>}
      </label>
      {children}
      {hint && <p className="text-sm text-ink-400">{hint}</p>}
    </div>
  );
}

const controlClasses =
  'w-full rounded-lg border border-ink-200 bg-white px-4 py-2.5 text-base text-ink-900 placeholder:text-ink-400 focus:border-udea-500 focus:outline-none disabled:bg-ink-50 disabled:text-ink-400';

type TextFieldProps = InputHTMLAttributes<HTMLInputElement> & {
  label: string;
  hint?: string;
};

export function TextField({ label, hint, id, required, ...rest }: TextFieldProps) {
  const fieldId = id ?? rest.name ?? label;
  return (
    <FieldWrapper label={label} htmlFor={fieldId} hint={hint} required={required}>
      <input id={fieldId} required={required} className={controlClasses} {...rest} />
    </FieldWrapper>
  );
}

type SelectFieldProps = SelectHTMLAttributes<HTMLSelectElement> & {
  label: string;
  hint?: string;
  children: ReactNode;
};

export function SelectField({
  label,
  hint,
  id,
  required,
  children,
  ...rest
}: SelectFieldProps) {
  const fieldId = id ?? rest.name ?? label;
  return (
    <FieldWrapper label={label} htmlFor={fieldId} hint={hint} required={required}>
      <select id={fieldId} required={required} className={controlClasses} {...rest}>
        {children}
      </select>
    </FieldWrapper>
  );
}
