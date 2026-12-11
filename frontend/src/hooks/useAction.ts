import { useState } from 'react';
import { errorMessage } from '../components/format';

type SuccessMessage<T> = string | ((result: T) => string);

export interface Action {
  run: <T>(operation: () => Promise<T>, successMessage?: SuccessMessage<T>) => Promise<boolean>;
  busy: boolean;
  error: string | undefined;
  success: string | undefined;
  clear: () => void;
}

export function useAction(): Action {
  const [busy, setBusy] = useState(false);
  const [error, setError] = useState<string>();
  const [success, setSuccess] = useState<string>();

  const clear = () => {
    setError(undefined);
    setSuccess(undefined);
  };

  const run = async <T>(operation: () => Promise<T>, successMessage?: SuccessMessage<T>) => {
    clear();
    setBusy(true);
    try {
      const result = await operation();
      setSuccess(typeof successMessage === 'function' ? successMessage(result) : successMessage);
      return true;
    } catch (reason) {
      setError(errorMessage(reason));
      return false;
    } finally {
      setBusy(false);
    }
  };

  return { run, busy, error, success, clear };
}
