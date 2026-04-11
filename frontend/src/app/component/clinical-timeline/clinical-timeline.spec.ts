import { ComponentFixture, TestBed } from '@angular/core/testing';

import { ClinicalTimeline } from './clinical-timeline';

describe('ClinicalTimeline', () => {
  let component: ClinicalTimeline;
  let fixture: ComponentFixture<ClinicalTimeline>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [ClinicalTimeline]
    })
    .compileComponents();

    fixture = TestBed.createComponent(ClinicalTimeline);
    component = fixture.componentInstance;
    await fixture.whenStable();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
