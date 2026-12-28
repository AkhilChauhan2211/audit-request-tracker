import { render, screen } from '@testing-library/react';
import { expect, test, vi } from 'vitest';
import AuditList from './AuditList.jsx';

test('shows the empty state when there are no audits', async () => {
  vi.stubGlobal('fetch', vi.fn().mockResolvedValue({
    ok: true, json: async () => ({ items: [], totalPages: 0, totalItems: 0 }),
  }));
  render(<AuditList />);
  expect(await screen.findByText(/No audits yet/)).toBeTruthy();
});
