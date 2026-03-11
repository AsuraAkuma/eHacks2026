import { Injectable } from "@angular/core";

@Injectable({ providedIn: 'root' })
export class ColorConverterService {
    private cache = new Map<string, string>();
    public hexToFilter(hexColor: string | null): string {
        if (!hexColor) return '';
        const key = hexColor.toLowerCase();
        if (this.cache.has(key)) return this.cache.get(key)!;
        // Normalize hex
        const hex = hexColor.replace('#', '').trim();
        const rgb = hex.length === 3 ? [
            parseInt(hex[0] + hex[0], 16),
            parseInt(hex[1] + hex[1], 16),
            parseInt(hex[2] + hex[2], 16)
        ] : [
            parseInt(hex.substring(0, 2), 16),
            parseInt(hex.substring(2, 4), 16),
            parseInt(hex.substring(4, 6), 16)
        ];

        // Helpers
        const clamp = (v: number, a = 0, b = 255) => Math.max(a, Math.min(b, v));

        function rgbToHsl(r: number, g: number, b: number) {
            r /= 255; g /= 255; b /= 255;
            const max = Math.max(r, g, b), min = Math.min(r, g, b);
            let h = 0, s = 0, l = (max + min) / 2;
            if (max !== min) {
                const d = max - min;
                s = l > 0.5 ? d / (2 - max - min) : d / (max + min);
                switch (max) {
                    case r: h = (g - b) / d + (g < b ? 6 : 0); break;
                    case g: h = (b - r) / d + 2; break;
                    case b: h = (r - g) / d + 4; break;
                }
                h /= 6;
            }
            return [h * 360, s, l];
        }

        function hslToRgb(h: number, s: number, l: number) {
            h /= 360;
            let r: number, g: number, b: number;
            if (s === 0) {
                r = g = b = l;
            } else {
                const hue2rgb = (p: number, q: number, t: number) => {
                    if (t < 0) t += 1;
                    if (t > 1) t -= 1;
                    if (t < 1 / 6) return p + (q - p) * 6 * t;
                    if (t < 1 / 2) return q;
                    if (t < 2 / 3) return p + (q - p) * (2 / 3 - t) * 6;
                    return p;
                };
                const q = l < 0.5 ? l * (1 + s) : l + s - l * s;
                const p = 2 * l - q;
                r = hue2rgb(p, q, h + 1 / 3);
                g = hue2rgb(p, q, h);
                b = hue2rgb(p, q, h - 1 / 3);
            }
            return [Math.round(r * 255), Math.round(g * 255), Math.round(b * 255)];
        }

        // Simulate CSS filters applied in order to an input rgb (starting from black)
        function applyFilters(params: number[], inputRgb: number[]) {
            // params: [invert(0-1), sepia(0-1), saturate(mult), hue(deg), brightness(mult), contrast(mult)]
            let [r, g, b] = inputRgb.map(v => v);

            // invert
            const inv = params[0];
            r = r * (1 - inv) + (255 - r) * inv;
            g = g * (1 - inv) + (255 - g) * inv;
            b = b * (1 - inv) + (255 - b) * inv;

            // sepia (matrix approximation)
            const s = params[1];
            if (s > 0) {
                const tr = 0.393 * r + 0.769 * g + 0.189 * b;
                const tg = 0.349 * r + 0.686 * g + 0.168 * b;
                const tb = 0.272 * r + 0.534 * g + 0.131 * b;
                r = r * (1 - s) + tr * s;
                g = g * (1 - s) + tg * s;
                b = b * (1 - s) + tb * s;
            }

            // saturate (convert to HSL, multiply S)
            const sat = params[2];
            if (sat !== 1) {
                let [hh, ss, ll] = rgbToHsl(r, g, b);
                ss = Math.max(0, Math.min(1, ss * sat));
                [r, g, b] = hslToRgb(hh, ss, ll);
            }

            // hue-rotate
            const hue = params[3];
            if (hue !== 0) {
                let [hh, ss, ll] = rgbToHsl(r, g, b);
                hh = (hh + hue) % 360;
                if (hh < 0) hh += 360;
                [r, g, b] = hslToRgb(hh, ss, ll);
            }

            // brightness (multiplier)
            const bright = params[4];
            r = r * bright; g = g * bright; b = b * bright;

            // contrast (multiplier, around 128)
            const contrast = params[5];
            r = (r - 128) * contrast + 128;
            g = (g - 128) * contrast + 128;
            b = (b - 128) * contrast + 128;

            return [clamp(r), clamp(g), clamp(b)];
        }

        // error metric (sum squared)
        function error(target: number[], sample: number[]) {
            return (target[0] - sample[0]) ** 2 + (target[1] - sample[1]) ** 2 + (target[2] - sample[2]) ** 2;
        }

        // Optimization: simulated annealing / random descent
        const target = rgb;
        const start = [0, 0, 1, 0, 1, 1];
        let best = start.slice();
        let bestVal = error(target, applyFilters(best, [0, 0, 0]));

        const rand = (a: number, b: number) => a + Math.random() * (b - a);

        for (let restart = 0; restart < 3; restart++) {
            let params = restart === 0 ? start.slice() : [Math.random(), Math.random(), rand(0.5, 2.5), rand(-180, 180), rand(0.5, 1.5), rand(0.5, 1.5)];
            let val = error(target, applyFilters(params, [0, 0, 0]));
            let step = 0.25;
            for (let iter = 0; iter < 200; iter++) {
                const candidate = params.slice();
                // mutate each parameter with decreasing step
                candidate[0] = Math.max(0, Math.min(1, candidate[0] + rand(-step, step)));
                candidate[1] = Math.max(0, Math.min(1, candidate[1] + rand(-step, step)));
                candidate[2] = Math.max(0, candidate[2] + rand(-step, step));
                candidate[3] = (candidate[3] + rand(-step * 180, step * 180));
                candidate[4] = Math.max(0, candidate[4] + rand(-step, step));
                candidate[5] = Math.max(0, candidate[5] + rand(-step, step));
                const candVal = error(target, applyFilters(candidate, [0, 0, 0]));
                if (candVal < val) {
                    params = candidate;
                    val = candVal;
                }
                if (val < bestVal) {
                    bestVal = val;
                    best = params.slice();
                }
                step *= 0.995;
            }
        }

        // Format filter string
        const invertPct = Math.round(best[0] * 100);
        const sepiaPct = Math.round(best[1] * 100);
        const saturateVal = Number(best[2].toFixed(2));
        const hueDeg = Math.round(best[3]);
        const brightVal = Number(best[4].toFixed(2));
        const contrastVal = Number(best[5].toFixed(2));

        const result = `invert(${invertPct}%) sepia(${sepiaPct}%) saturate(${saturateVal}) hue-rotate(${hueDeg}deg) brightness(${brightVal}) contrast(${contrastVal})`;
        this.cache.set(key, result);
        return result;
    }
}

