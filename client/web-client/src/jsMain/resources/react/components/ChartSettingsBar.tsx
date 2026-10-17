import { ReactNode } from 'react';
import { TimeGranularity } from '../api/analyticsApi';
import { granularityOptions } from '../lib/chartAssembly';
import { Card, CardContent } from './ui/card';
import { DatePicker } from './ui/date-picker';
import { Select, SelectContent, SelectItem, SelectTrigger, SelectValue } from './ui/select';

export interface ChartSettings {
    granularity: TimeGranularity;
    fromDate: string;
    toDate: string;
    targetCurrency: string;
}

interface ChartSettingsBarProps {
    settings: ChartSettings;
    currencies: string[];
    onChange: (settings: ChartSettings) => void;
    children?: ReactNode;
}

function shiftDay(dateStr: string, days: number): string {
    const date = new Date(`${dateStr}T00:00:00`);
    date.setDate(date.getDate() + days);
    const month = String(date.getMonth() + 1).padStart(2, '0');
    const day = String(date.getDate()).padStart(2, '0');
    return `${date.getFullYear()}-${month}-${day}`;
}

function ChartSettingsBar({ settings, currencies, onChange, children }: ChartSettingsBarProps) {
    const currencyOptions = !settings.targetCurrency || currencies.includes(settings.targetCurrency)
        ? currencies
        : [settings.targetCurrency, ...currencies];

    return (
        <Card className="mb-6">
            <CardContent className="pt-6">
                <div className="flex flex-wrap items-end gap-4">
                    <div className="flex flex-col gap-1">
                        <label className="text-sm text-muted-foreground">Granularity</label>
                        <Select
                            value={settings.granularity}
                            onValueChange={(v) => onChange({ ...settings, granularity: v as TimeGranularity })}
                        >
                            <SelectTrigger className="w-[140px] h-9">
                                <SelectValue />
                            </SelectTrigger>
                            <SelectContent>
                                {granularityOptions.map(g => (
                                    <SelectItem key={g.value} value={g.value}>{g.label}</SelectItem>
                                ))}
                            </SelectContent>
                        </Select>
                    </div>
                    <div className="flex flex-col gap-1">
                        <label className="text-sm text-muted-foreground">From</label>
                        <DatePicker
                            value={settings.fromDate}
                            onChange={(v) => onChange({ ...settings, fromDate: v })}
                            maxDate={shiftDay(settings.toDate, -1)}
                            className="w-[160px]"
                        />
                    </div>
                    <div className="flex flex-col gap-1">
                        <label className="text-sm text-muted-foreground">To</label>
                        <DatePicker
                            value={settings.toDate}
                            onChange={(v) => onChange({ ...settings, toDate: v })}
                            minDate={shiftDay(settings.fromDate, 1)}
                            className="w-[160px]"
                        />
                    </div>
                    <div className="flex flex-col gap-1">
                        <label className="text-sm text-muted-foreground">Currency</label>
                        <Select
                            value={settings.targetCurrency}
                            onValueChange={(v) => onChange({ ...settings, targetCurrency: v })}
                        >
                            <SelectTrigger className="w-[120px] h-9">
                                <SelectValue />
                            </SelectTrigger>
                            <SelectContent>
                                {currencyOptions.map(c => (
                                    <SelectItem key={c} value={c}>{c}</SelectItem>
                                ))}
                            </SelectContent>
                        </Select>
                    </div>
                    {children}
                </div>
            </CardContent>
        </Card>
    );
}

export default ChartSettingsBar;
