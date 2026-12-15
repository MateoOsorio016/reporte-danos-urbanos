import { cleanup, fireEvent, render, screen } from '@testing-library/react';
import { afterEach, expect, it, vi } from 'vitest';
import { App } from '../App';
import { ReportDetail } from '../components/ReportDetail';
import { mapReport } from '../api/mapReport';
import { SAMPLE_REPORTS } from '../api/sampleReports';

afterEach(cleanup);

it('filtra, abre el detalle y lo cierra', async () => {
  render(<App />);
  expect((await screen.findByTestId('count')).textContent).toBe('Reportes: 4');

  fireEvent.change(screen.getByTestId('filter-category'), { target: { value: 'pothole' } });
  expect(screen.getByTestId('count').textContent).toBe('Reportes: 2');

  fireEvent.click(screen.getByTestId('report-item-1'));
  expect(screen.getByTestId('report-detail').textContent).toContain('Dirección de ejemplo 1');

  fireEvent.click(screen.getByTestId('close-detail'));
  expect(screen.queryByTestId('report-detail')).toBeNull();

  fireEvent.change(screen.getByTestId('filter-status'), { target: { value: 'in_review' } });
  expect(screen.getByText('No hay reportes con esos filtros.')).toBeTruthy();
});

it('muestra la foto cuando existe', () => {
  const report = { ...mapReport(SAMPLE_REPORTS[0]), photoUrl: 'http://api/foto.jpg' };
  render(<ReportDetail report={report} onClose={vi.fn()} />);
  expect(screen.getByRole('img').getAttribute('src')).toBe('http://api/foto.jpg');
});
