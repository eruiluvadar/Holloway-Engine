/*
 * Holloway Engine
 * Copyright (C) 2026 Ilúvatar
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 * GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with this program.  If not, see <https://www.gnu.org/licenses/>.
 */

#![deny(unsafe_op_in_unsafe_fn)]
pub struct Globe { w: usize, h: usize, ids: Vec<u16>, look: Vec<u8>, lw: usize, lh: usize }
#[derive(Clone, Copy)] pub struct View { pub lon: f32, pub lat: f32, pub zoom: f32 }
type V = [f32; 3];
fn mix(a: V, b: V, t: f32) -> V { [a[0] + (b[0] - a[0]) * t, a[1] + (b[1] - a[1]) * t, a[2] + (b[2] - a[2]) * t] }
impl Globe {
    pub fn new(w: usize, h: usize, ids: Vec<u16>, lw: usize, lh: usize, look: Vec<u8>) -> Option<Globe> { (w > 0 && h > 0 && lw > 0 && lh > 0 && ids.len() == w * h && look.len() == lw * lh * 3).then_some(Globe { w, h, ids, look, lw, lh }) }
    fn cell(&self, x: i64, y: i64) -> usize { (y.clamp(0, self.h as i64 - 1) as usize) * self.w + x.rem_euclid(self.w as i64) as usize }

    fn hit(v: View, sx: f32, sy: f32) -> Option<(f32, f32, V)> { let (x, y) = (sx / v.zoom, sy / v.zoom); let r = x * x + y * y; if r >= 1.0 { return None; } let z = (1.0 - r).sqrt(); let (s, c) = v.lat.sin_cos(); let (yy, zz) = (y * c + z * s, z * c - y * s); Some((v.lon + x.atan2(zz), yy.clamp(-1.0, 1.0).asin(), [x, y, z])) }
    fn grid(&self, lon: f32, lat: f32) -> (f32, f32) { use std::f32::consts::PI; ((lon / (2.0 * PI) + 0.5) * self.w as f32, (0.5 - lat / PI) * self.h as f32) }
    pub fn pick(&self, v: View, sx: f32, sy: f32) -> i32 { Self::hit(v, sx, sy).map_or(-1, |(lo, la, _)| { let (x, y) = self.grid(lo, la); self.ids[self.cell(x.floor() as i64, y.floor() as i64)] as i32 - 1 }) }

    fn smooth(&self, x: f32, y: f32) -> usize { let (i, j) = (x.floor(), y.floor()); let (f, g) = (x - i - 0.5, y - j - 0.5); let w = |t: f32| [0.5 * (0.5 - t) * (0.5 - t), 0.75 - t * t, 0.5 * (0.5 + t) * (0.5 + t)]; let (a, b) = (w(f), w(g)); let mut id = [0usize; 9]; let mut k = [0f32; 9]; for r in 0..3 { for q in 0..3 { let v = self.ids[self.cell(i as i64 + q as i64 - 1, j as i64 + r as i64 - 1)] as usize; let n = r * 3 + q; let at = (0..n).find(|&e| k[e] > 0.0 && id[e] == v).unwrap_or(n); id[at] = v; k[at] += a[q] * b[r]; } } let mut best = 0; for e in 1..9 { if k[e] > k[best] { best = e; } } id[best] }

    fn picture(&self, lon: f32, lat: f32) -> V { use std::f32::consts::PI; let x = (lon / (2.0 * PI) + 0.5) * self.lw as f32 - 0.5; let y = (0.5 - lat / PI) * self.lh as f32 - 0.5; let (i, j) = (x.floor(), y.floor()); let (f, g) = (x - i, y - j); let c = |a: i64, b: i64| { let k = (b.clamp(0, self.lh as i64 - 1) as usize * self.lw + a.rem_euclid(self.lw as i64) as usize) * 3; [self.look[k] as f32 / 255.0, self.look[k + 1] as f32 / 255.0, self.look[k + 2] as f32 / 255.0] }; let (i, j) = (i as i64, j as i64); mix(mix(c(i, j), c(i + 1, j), f), mix(c(i, j + 1), c(i + 1, j + 1), f), g) }
    fn colour(&self, v: View, sx: f32, sy: f32, col: &[u32], px: f32) -> [u8; 4] {
        let Some((lon, lat, n)) = Self::hit(v, sx, sy) else { let r = ((sx * sx + sy * sy).sqrt() / v.zoom - 1.0).max(0.0); let g = (-r * 16.0).exp(); return [(6.0 + 30.0 * g) as u8, (8.0 + 46.0 * g) as u8, (16.0 + 76.0 * g) as u8, 255]; };
        let (x, y) = self.grid(lon, lat); let cells = px * self.w as f32 / 6.28; let close = cells < 0.7; let at = |x: f32, y: f32| if close { self.smooth(x, y) } else { self.ids[self.cell(x.floor() as i64, y.floor() as i64)] as usize };
        let id = at(x, y); let is_sea = |q: usize| q == 0 || col.get(q - 1).is_some_and(|c| c >> 24 == 1); let mut out = self.picture(lon, lat); let s = cells.max(0.12) * 0.75;
        if !is_sea(id) {
            let p = col.get(id - 1).copied().unwrap_or(0x808080); let own = [(p >> 16 & 255) as f32 / 255.0, (p >> 8 & 255) as f32 / 255.0, (p & 255) as f32 / 255.0]; out = mix(out, own, 0.62);
            let (mut nation, mut province) = (false, false); for (dx, dy) in [(s, 0.0), (-s, 0.0), (0.0, s), (0.0, -s)] { let q = at(x + dx, y + dy); if q != id { if is_sea(q) || col.get(q - 1).copied().unwrap_or(0) & 0xffffff != p & 0xffffff { nation = true; } else { province = true; } } }
            if nation { out = mix(out, [0.02, 0.02, 0.03], 0.85); } else if province && v.zoom > 1.3 { let dash = ((sx + sy * 0.6) / (px * v.zoom) / 5.0).rem_euclid(2.0) < 1.15; if dash { out = mix(out, [0.02, 0.02, 0.03], 0.55); } }
        } else if v.zoom > 2.5 && id != 0 && [(s * 0.8, 0.0), (0.0, s * 0.8)].iter().any(|&(dx, dy)| { let q = at(x + dx, y + dy); q != id && q != 0 && is_sea(q) }) { out = mix(out, [0.45, 0.50, 0.60], 0.16); }
        let shade = 0.55 + 0.45 * n[2].powf(0.55); let rim = (1.0 - n[2]).powi(4) * 0.5; out = mix([out[0] * shade, out[1] * shade, out[2] * shade], [0.22, 0.32, 0.50], rim); [(out[0].clamp(0.0, 1.0) * 255.0) as u8, (out[1].clamp(0.0, 1.0) * 255.0) as u8, (out[2].clamp(0.0, 1.0) * 255.0) as u8, 255] }

    pub fn draw(&self, v: View, col: &[u32], w: usize, h: usize, out: &mut [u8]) { if w == 0 || h == 0 || out.len() < w * h * 4 { return; } let half = w.min(h) as f32 / 2.0; let px = 1.0 / (half * v.zoom); let n = std::thread::available_parallelism().map_or(2, |x| x.get()).min(4); let rows = h.div_ceil(n);
        std::thread::scope(|s| for (t, part) in out[..w * h * 4].chunks_mut(rows * w * 4).enumerate() { s.spawn(move || for (j, row) in part.chunks_mut(w * 4).enumerate() { let y = (h as f32 / 2.0 - (t * rows + j) as f32 - 0.5) / half; for (i, p) in row.chunks_mut(4).enumerate() { p.copy_from_slice(&self.colour(v, (i as f32 + 0.5 - w as f32 / 2.0) / half, y, col, px)); } }); }); }
}

#[no_mangle] pub unsafe extern "C" fn hw_globe_new(w: u32, h: u32, ids: *const u16, lw: u32, lh: u32, look: *const u8) -> *mut Globe { if ids.is_null() || look.is_null() || w > 16384 || h > 8192 || lw > 16384 || lh > 8192 { return std::ptr::null_mut(); } let (a, b) = unsafe { (std::slice::from_raw_parts(ids, w as usize * h as usize).to_vec(), std::slice::from_raw_parts(look, lw as usize * lh as usize * 3).to_vec()) }; Globe::new(w as usize, h as usize, a, lw as usize, lh as usize, b).map_or(std::ptr::null_mut(), |g| Box::into_raw(Box::new(g))) }
#[no_mangle] pub unsafe extern "C" fn hw_globe_draw(g: *const Globe, lon: f32, lat: f32, zoom: f32, col: *const u32, cols: u32, w: u32, h: u32, out: *mut u8) -> i32 { if g.is_null() || col.is_null() || out.is_null() || w > 8192 || h > 8192 || !(zoom > 0.0) { return 0; } let (g, c, o) = unsafe { (&*g, std::slice::from_raw_parts(col, cols as usize), std::slice::from_raw_parts_mut(out, w as usize * h as usize * 4)) }; g.draw(View { lon, lat, zoom }, c, w as usize, h as usize, o); 1 }
#[no_mangle] pub unsafe extern "C" fn hw_globe_pick(g: *const Globe, lon: f32, lat: f32, zoom: f32, sx: f32, sy: f32) -> i32 { if g.is_null() || !(zoom > 0.0) { return -1; } unsafe { &*g }.pick(View { lon, lat, zoom }, sx, sy) }
#[no_mangle] pub unsafe extern "C" fn hw_globe_free(g: *mut Globe) { if !g.is_null() { drop(unsafe { Box::from_raw(g) }); } }
#[cfg(test)] mod tests { use super::*;
    fn g() -> Globe { let (w, h) = (360, 180); let mut ids = vec![0u16; w * h]; ids[40 * w + 190] = 7; Globe::new(w, h, ids, 20, 10, vec![90; 600]).unwrap() }
    #[test] fn picks_the_centre() { let v = View { lon: 10.5f32.to_radians(), lat: 49.5f32.to_radians(), zoom: 1.0 }; assert_eq!(g().pick(v, 0.0, 0.0), 6); assert_eq!(g().pick(v, 0.99, 0.99), -1); }
    #[test] fn survives_every_view() { let g = g(); let mut o = vec![0u8; 64 * 40 * 4]; for lat in -9..=9 { for lon in -20..20 { for z in [0.2, 1.0, 30.0] { g.draw(View { lon: lon as f32, lat: lat as f32 * 0.174, zoom: z }, &[1, 2], 64, 40, &mut o); } } } g.draw(View { lon: 0.0, lat: 0.0, zoom: 1.0 }, &[], 64, 40, &mut o[..10]); }
    #[test] fn refuses_wrong_sizes() { assert!(Globe::new(10, 10, vec![0; 99], 2, 2, vec![0; 12]).is_none()); assert!(Globe::new(10, 10, vec![0; 100], 2, 2, vec![0; 11]).is_none()); } }
