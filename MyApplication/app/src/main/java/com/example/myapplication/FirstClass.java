package com.example.myapplication;

class FirstClass {
    int sum;
    int num01;
    int num02; // 멤버변수
    FirstClass() { // 기본 생성자 // 추가적인 생성자가 필요없는경우생략가능
        this.num01 = 0;
        this.num02 = 0;
    }
    FirstClass(int num01) { // 생성자 오버로딩 : 두 개 이상의 서로 다른 형태의 생성자를선언하는행위
        this.num01 = num01; // 매개변수값을 멤버변수에 저장
        this.num02 = 0;
    }
    FirstClass(int num01, int num02) {
        this.num01 = num01;
        this.num02 = num02;
    }
    int calPlus(int a, int b) {
        sum = num01 + num02 + a + b;
        return sum;
    }
    int calMinus(int a, int b) {
        sum = num01 + num02 + a - b;
        return sum;
    }
}