import { Component, Input, computed, signal } from '@angular/core';
import { FormControl, ReactiveFormsModule } from '@angular/forms';
import { MatCardModule } from '@angular/material/card';
import { MatFormFieldModule } from '@angular/material/form-field';
import { MatInputModule } from '@angular/material/input';
import { MatSelectModule } from '@angular/material/select';
import { ClassifiedGap, GapBucket } from '../../api/learning-dashboard.util';

@Component({
  selector: 'app-skill-gaps',
  standalone: true,
  imports: [ReactiveFormsModule, MatCardModule, MatFormFieldModule, MatInputModule, MatSelectModule],
  template: `
    <mat-card appearance="outlined">
      <mat-card-header>
        <mat-card-title>Skill gap analysis</mat-card-title>
        <mat-card-subtitle>Missing, weak, and strong signals from practice & mocks</mat-card-subtitle>
      </mat-card-header>
      <mat-card-content>
        <div class="filters">
          <mat-form-field appearance="outline" class="grow">
            <mat-label>Search topics</mat-label>
            <input matInput [formControl]="searchCtrl" />
          </mat-form-field>
          <mat-form-field appearance="outline">
            <mat-label>Technology group</mat-label>
            <mat-select [formControl]="groupCtrl">
              <mat-option value="">All</mat-option>
              @for (g of groups(); track g) {
                <mat-option [value]="g">{{ g }}</mat-option>
              }
            </mat-select>
          </mat-form-field>
          <mat-form-field appearance="outline">
            <mat-label>Bucket</mat-label>
            <mat-select [formControl]="bucketCtrl">
              <mat-option value="">All</mat-option>
              <mat-option value="MISSING">Missing</mat-option>
              <mat-option value="WEAK">Weak</mat-option>
              <mat-option value="STRONG">Strong</mat-option>
            </mat-select>
          </mat-form-field>
        </div>

        <div class="columns">
          <section>
            <h3>Missing skills</h3>
            @for (g of filtered('MISSING'); track g.topic) {
              <div class="gap">
                <div class="top">
                  <strong>{{ g.topic }}</strong>
                  <span class="sev high">{{ g.severity }}</span>
                </div>
                <div class="meta">{{ g.technologyGroup }} · freq {{ g.frequency }}</div>
              </div>
            } @empty {
              <p class="muted">None detected</p>
            }
          </section>
          <section>
            <h3>Weak skills</h3>
            @for (g of filtered('WEAK'); track g.topic) {
              <div class="gap">
                <div class="top">
                  <strong>{{ g.topic }}</strong>
                  <span class="sev med">{{ g.severity }}</span>
                </div>
                <div class="meta">{{ g.technologyGroup }} · freq {{ g.frequency }}</div>
              </div>
            } @empty {
              <p class="muted">None detected</p>
            }
          </section>
          <section>
            <h3>Strong skills</h3>
            @for (g of filtered('STRONG'); track g.topic) {
              <div class="gap">
                <div class="top">
                  <strong>{{ g.topic }}</strong>
                  <span class="sev low">{{ g.severity }}</span>
                </div>
                <div class="meta">{{ g.technologyGroup }} · freq {{ g.frequency }}</div>
              </div>
            } @empty {
              <p class="muted">None detected</p>
            }
          </section>
        </div>
      </mat-card-content>
    </mat-card>
  `,
  styles: [
    `
      .filters {
        display: flex;
        flex-wrap: wrap;
        gap: 0.5rem;
        margin-bottom: 0.5rem;
      }
      .grow {
        flex: 1 1 180px;
      }
      .columns {
        display: grid;
        grid-template-columns: 1fr 1fr 1fr;
        gap: 0.75rem;
      }
      h3 {
        margin: 0 0 0.5rem;
        font-size: 0.95rem;
      }
      .gap {
        border: 1px solid #e2e8f0;
        border-radius: 8px;
        padding: 0.5rem 0.65rem;
        margin-bottom: 0.4rem;
        background: #f8fafc;
      }
      .top {
        display: flex;
        justify-content: space-between;
        gap: 0.5rem;
        align-items: center;
      }
      .meta {
        font-size: 0.75rem;
        color: #64748b;
        margin-top: 0.2rem;
      }
      .sev {
        font-size: 0.65rem;
        font-weight: 700;
        padding: 0.1rem 0.4rem;
        border-radius: 999px;
      }
      .high {
        background: #fee2e2;
        color: #991b1b;
      }
      .med {
        background: #fef3c7;
        color: #92400e;
      }
      .low {
        background: #dcfce7;
        color: #166534;
      }
      .muted {
        color: #94a3b8;
        font-size: 0.9rem;
      }
      @media (max-width: 900px) {
        .columns {
          grid-template-columns: 1fr;
        }
      }
    `,
  ],
})
export class SkillGapsComponent {
  private readonly gapsSignal = signal<ClassifiedGap[]>([]);

  @Input() set gaps(value: ClassifiedGap[]) {
    this.gapsSignal.set(value || []);
  }

  readonly searchCtrl = new FormControl('', { nonNullable: true });
  readonly groupCtrl = new FormControl('', { nonNullable: true });
  readonly bucketCtrl = new FormControl('', { nonNullable: true });
  readonly search = signal('');
  readonly group = signal('');
  readonly bucket = signal('');

  constructor() {
    this.searchCtrl.valueChanges.subscribe((v) => this.search.set(v));
    this.groupCtrl.valueChanges.subscribe((v) => this.group.set(v));
    this.bucketCtrl.valueChanges.subscribe((v) => this.bucket.set(v));
  }

  readonly groups = computed(() =>
    Array.from(new Set(this.gapsSignal().map((g) => g.technologyGroup))).sort()
  );

  filtered(bucket: GapBucket): ClassifiedGap[] {
    const q = this.search().trim().toLowerCase();
    const group = this.group();
    const bucketFilter = this.bucket();
    return this.gapsSignal().filter((g) => {
      if (g.bucket !== bucket) {
        return false;
      }
      if (bucketFilter && g.bucket !== bucketFilter) {
        return false;
      }
      if (group && g.technologyGroup !== group) {
        return false;
      }
      if (q && !g.topic.toLowerCase().includes(q) && !g.technologyGroup.toLowerCase().includes(q)) {
        return false;
      }
      return true;
    });
  }
}
