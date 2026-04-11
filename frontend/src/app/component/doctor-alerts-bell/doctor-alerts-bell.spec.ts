import { ComponentFixture, TestBed } from '@angular/core/testing';

import { DoctorAlertsBell } from './doctor-alerts-bell';

describe('DoctorAlertsBell', () => {
  let component: DoctorAlertsBell;
  let fixture: ComponentFixture<DoctorAlertsBell>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [DoctorAlertsBell]
    })
    .compileComponents();

    fixture = TestBed.createComponent(DoctorAlertsBell);
    component = fixture.componentInstance;
    await fixture.whenStable();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });
});
