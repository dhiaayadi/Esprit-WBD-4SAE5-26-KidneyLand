import { ComponentFixture, TestBed } from '@angular/core/testing';

import { HospitalizationReport } from './hospitalization-report';

describe('HospitalizationReport', () => {
  let component: HospitalizationReport;
  let fixture: ComponentFixture<HospitalizationReport>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [HospitalizationReport]
    })
    .compileComponents();

    fixture = TestBed.createComponent(HospitalizationReport);
    component = fixture.componentInstance;
    await fixture.whenStable();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
