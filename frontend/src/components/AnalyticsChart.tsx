import React from 'react';
import { BarChart3, Star } from 'lucide-react';
import type { EventMetric } from '../types';

interface AnalyticsChartProps {
  metrics: EventMetric[];
  title?: string;
}

export const AnalyticsChart: React.FC<AnalyticsChartProps> = ({
  metrics,
  title = 'Registrations vs Attendance Analytics',
}) => {
  const maxVal = Math.max(1, ...metrics.map((m) => Math.max(m.totalCapacity, m.registrations)));

  return (
    <div className="rounded-2xl border border-slate-200 bg-white p-6 shadow-sm">
      <div className="mb-4 flex flex-wrap items-center justify-between gap-2">
        <div className="flex items-center gap-2 text-lg font-bold text-[#111827]">
          <BarChart3 className="h-5 w-5 text-[#4F46E5]" />
          <h2>{title}</h2>
        </div>
        <div className="flex items-center gap-4 text-xs font-medium">
          <span className="flex items-center gap-1.5">
            <span className="h-2.5 w-2.5 rounded-sm bg-[#4F46E5]" /> Registered
          </span>
          <span className="flex items-center gap-1.5">
            <span className="h-2.5 w-2.5 rounded-sm bg-[#16A34A]" /> Attended (Checked-In)
          </span>
        </div>
      </div>

      {metrics.length === 0 ? (
        <p className="text-sm text-slate-500">No event metrics yet.</p>
      ) : (
        <div className="space-y-4">
          {metrics.map((m) => {
            const regPct = Math.round((m.registrations / maxVal) * 100);
            const attPct = Math.round((m.attendance / maxVal) * 100);
            return (
              <div key={m.eventId} className="rounded-xl bg-[#F9FAFB] p-3.5">
                <div className="flex flex-wrap items-center justify-between gap-2 text-xs font-bold text-[#111827]">
                  <div className="flex items-center gap-2">
                    <span className="rounded bg-indigo-100 px-1.5 py-0.5 text-[10px] text-[#4F46E5]">
                      {m.eventKind}
                    </span>
                    <span>{m.title}</span>
                  </div>
                  <div className="flex items-center gap-3">
                    {m.averageRating > 0 && (
                      <span className="inline-flex items-center gap-1 text-[#111827]">
                        <Star className="h-3.5 w-3.5 fill-[#F59E0B] text-[#F59E0B]" />
                        {m.averageRating}
                      </span>
                    )}
                    <span className="text-[#16A34A]">₹{m.revenue}</span>
                  </div>
                </div>

                {/* Registrations Bar */}
                <div className="mt-2.5 space-y-1.5">
                  <div className="flex items-center gap-2 text-[11px]">
                    <span className="w-24 text-slate-600">Registrations</span>
                    <div className="h-2.5 flex-1 overflow-hidden rounded-full bg-slate-200">
                      <div
                        className="h-full rounded-full bg-[#4F46E5]"
                        style={{ width: `${Math.min(100, regPct)}%` }}
                      />
                    </div>
                    <span className="w-20 text-right font-semibold text-[#111827]">
                      {m.registrations}/{m.totalCapacity}
                    </span>
                  </div>

                  {/* Attendance Bar */}
                  <div className="flex items-center gap-2 text-[11px]">
                    <span className="w-24 text-slate-600">Attendance</span>
                    <div className="h-2.5 flex-1 overflow-hidden rounded-full bg-slate-200">
                      <div
                        className="h-full rounded-full bg-[#16A34A]"
                        style={{ width: `${Math.min(100, attPct)}%` }}
                      />
                    </div>
                    <span className="w-20 text-right font-semibold text-[#16A34A]">
                      {m.attendance} checked in
                    </span>
                  </div>
                </div>
              </div>
            );
          })}
        </div>
      )}
    </div>
  );
};
