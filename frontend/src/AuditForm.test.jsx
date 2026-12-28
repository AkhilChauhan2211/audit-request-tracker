import { cleanup, fireEvent, render, screen } from '@testing-library/react';
import { afterEach, expect, test, vi } from 'vitest';
import AuditForm from './AuditForm.jsx';

afterEach(() => {
  cleanup();
  vi.unstubAllGlobals();
});

const submit = (value) => {
  fireEvent.change(screen.getByLabelText('URL to audit'), { target: { value } });
  fireEvent.click(screen.getByRole('button', { name: 'Add audit' }));
};

test('rejects an invalid URL without calling the server', () => {
  const fetch = vi.fn();
  vi.stubGlobal('fetch', fetch);
  render(<AuditForm onCreated={() => {}} />);
  submit('hello');
  expect(screen.getByRole('alert').textContent).toMatch(/full http or https URL/);
  expect(fetch).not.toHaveBeenCalled();
});

test('shows the duplicate error from the server', async () => {
  vi.stubGlobal('fetch', vi.fn().mockResolvedValue({
    ok: false,
    json: async () => ({ message: 'This URL has already been submitted', fieldErrors: { url: 'Duplicate URL' } }),
  }));
  render(<AuditForm onCreated={() => {}} />);
  submit('https://example.com');
  expect(await screen.findByText('This URL has already been submitted')).toBeTruthy();
});
