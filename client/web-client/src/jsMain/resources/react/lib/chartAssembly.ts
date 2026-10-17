import { useEffect, useState } from 'react';
import { MetricsReport, MetricsStreamBuckets, MetricsStreamValue, MetricUnit, TimeGranularity } from '../api/analyticsApi';
import { ChartLine, MultiSeriesChartDataPoint } from '../components/MultiSeriesChart';

const metricLabels: Record<string, string> = {
    BALANCE: 'Balance',
    NET_CHANGE: 'Net Change',
    TOTAL_INVESTMENT: 'Total Investment',
    CURRENT_INVESTMENT: 'Current Investment',
    TOTAL_INSTRUMENT_VALUE: 'Total Instrument Value',
    CURRENCY_VALUE: 'Currency Value',
    TOTAL_PROFIT: 'Total Profit',
    CURRENT_PROFIT: 'Current Profit',
    TOTAL_INTEREST_RATE: 'Total Interest Rate',
    CURRENT_INTEREST_RATE: 'Current Interest Rate',
};

export function metricLabel(name: string): string {
    return metricLabels[name] ?? name;
}

export const granularityOptions: { value: TimeGranularity; label: string }[] = [
    { value: 'DAILY', label: 'Daily' },
    { value: 'WEEKLY', label: 'Weekly' },
    { value: 'MONTHLY', label: 'Monthly' },
    { value: 'YEARLY', label: 'Yearly' },
];

export const lookbackUnitOptions: { value: 'DAY' | 'WEEK' | 'MONTH' | 'YEAR'; label: string }[] = [
    { value: 'DAY', label: 'Days' },
    { value: 'WEEK', label: 'Weeks' },
    { value: 'MONTH', label: 'Months' },
    { value: 'YEAR', label: 'Years' },
];

// validated categorical palettes (muted hues; fixed slot order maximizes colorblind separation)
const QUERY_HUES_LIGHT = [
    '#2a78d6', '#1baf7a', '#eda100', '#e34948',
    '#eb6834', '#e87ba4', '#008300', '#4a3aa7',
];
const QUERY_HUES_DARK = [
    '#3987e5', '#199e70', '#c98500', '#e66767',
    '#d95926', '#d55181', '#008300', '#9085e9',
];

export function queryHue(index: number, darkTheme: boolean): string {
    const hues = darkTheme ? QUERY_HUES_DARK : QUERY_HUES_LIGHT;
    return hues[index % hues.length];
}

export function useIsDarkTheme(): boolean {
    const [dark, setDark] = useState(() => document.documentElement.classList.contains('dark'));
    useEffect(() => {
        const observer = new MutationObserver(() =>
            setDark(document.documentElement.classList.contains('dark')));
        observer.observe(document.documentElement, { attributes: true, attributeFilter: ['class'] });
        return () => observer.disconnect();
    }, []);
    return dark;
}

export function formatBucketLabel(dateTime: string, granularity: TimeGranularity): string {
    const date = new Date(dateTime);
    switch (granularity) {
        case 'DAILY':
            return date.toLocaleDateString(undefined, { month: 'short', day: 'numeric' });
        case 'WEEKLY':
            return date.toLocaleDateString(undefined, { month: 'short', day: 'numeric' });
        case 'MONTHLY':
            return date.toLocaleDateString(undefined, { year: 'numeric', month: 'short' });
        case 'YEARLY':
            return date.getFullYear().toString();
    }
}

export function formatValue(rawValue: string | undefined, unit: string): number {
    const value = rawValue !== undefined ? parseFloat(rawValue) : 0;
    return unit === 'PERCENTAGE' ? Math.round(value * 100) / 100 : Math.round(value);
}

export interface ChartQueryView {
    id: string;
    label: string;
    metric: string;
    fundIds: string[];
    accountIds: string[];
    categories: string[];
    unitValues: string[];
    visible?: boolean;
}

export function emptyStreamReport(
    buckets: MetricsStreamBuckets,
    queries: ChartQueryView[],
    unitOf: (metric: string) => MetricUnit,
    targetCurrency: string
): MetricsReport {
    return {
        granularity: buckets.granularity,
        buckets: buckets.buckets,
        series: queries.map(query => ({
            queryId: query.id,
            metric: query.metric,
            unit: unitOf(query.metric),
            currency: unitOf(query.metric) === 'CURRENCY' ? targetCurrency : null,
            values: buckets.buckets.map(() => '0'),
        })),
    };
}

export function mergeStreamValue(report: MetricsReport, value: MetricsStreamValue): MetricsReport {
    const bucketIndex = report.buckets.indexOf(value.bucket);
    if (bucketIndex < 0) return report;
    return {
        ...report,
        series: report.series.map(series => {
            if (series.queryId !== value.queryId) return series;
            const values = [...series.values];
            values[bucketIndex] = value.value;
            return { ...series, values };
        }),
    };
}

export function autoQueryLabel(
    query: { metric: string; fundIds: string[]; accountIds: string[]; categories: string[]; unitValues: string[] },
    fundName: (id: string) => string,
    accountName: (id: string) => string,
    categoryName: (id: string) => string
): string {
    const filterParts: string[] = [];
    if (query.fundIds.length > 0) {
        const names = query.fundIds.map(fundName);
        filterParts.push(names.length <= 2 ? names.join(', ') : `${names.length} funds`);
    }
    if (query.accountIds.length > 0) {
        const names = query.accountIds.map(accountName);
        filterParts.push(names.length <= 2 ? names.join(', ') : `${names.length} accounts`);
    }
    if (query.categories.length > 0) {
        const names = query.categories.map(categoryName);
        filterParts.push(names.length <= 2 ? names.join(', ') : `${names.length} categories`);
    }
    if (query.unitValues.length > 0) {
        filterParts.push(query.unitValues.length <= 2 ? query.unitValues.join(', ') : `${query.unitValues.length} units`);
    }
    const filterSuffix = filterParts.length > 0 ? ` (${filterParts.join(' · ')})` : '';
    return `${metricLabel(query.metric)}${filterSuffix}`;
}

export function buildChartModel(
    report: MetricsReport,
    queries: ChartQueryView[],
    darkTheme: boolean
): { data: MultiSeriesChartDataPoint[]; lines: ChartLine[] } {
    const lines: ChartLine[] = [];
    const data: MultiSeriesChartDataPoint[] = report.buckets.map(bucket => ({
        label: formatBucketLabel(bucket, report.granularity),
    }));
    queries.forEach((query, queryIndex) => {
        if (query.visible === false) return;
        const series = report.series.find(s => s.queryId === query.id);
        if (!series) return;
        lines.push({
            key: query.id,
            name: query.label,
            color: queryHue(queryIndex, darkTheme),
            unit: series.unit,
        });
        series.values.forEach((value, bucketIndex) => {
            data[bucketIndex][query.id] = formatValue(value, series.unit);
        });
    });
    return { data, lines };
}
