import type { Screening } from '../api/types';

export function dayOf(screening: Screening): string {
  return screening.startTime.slice(0, 10);
}

export function upcomingScreenings(screenings: Screening[]): Screening[] {
  const now = Date.now();
  return screenings
    .filter((screening) => new Date(screening.startTime).getTime() > now)
    .sort((first, second) => first.startTime.localeCompare(second.startTime));
}

export function screeningDays(screenings: Screening[]): string[] {
  return [...new Set(screenings.map(dayOf))].sort();
}

export function groupByHall(screenings: Screening[]): Map<number, Screening[]> {
  const halls = new Map<number, Screening[]>();
  screenings.forEach((screening) => halls.set(screening.hallId, [...(halls.get(screening.hallId) ?? []), screening]));
  return halls;
}
