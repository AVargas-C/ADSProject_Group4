// ADS I Class Project
// Chisel Introduction
//
// Chair of Electronic Design Automation, RPTU in Kaiserslautern
// File created on 18/10/2022 by Tobias Jauch (@tojauch)

package readserial

import chisel3._
import chisel3.util._


/** controller class */
class Controller extends Module{
  
  val io = IO(new Bundle {
    val rxd = Input(UInt(1.W));
    val cnt_s = Input(UInt(3.W));
    val cnt_en = Output(UInt(1.W));
    val valid = Output(UInt(1.W));
    })

  // internal variables
 
  val idle = 0.U(1.W);
  val rec = 1.U(1.W);

  val state = RegInit(idle);
  val validReg = RegInit(0.U(1.W));
  
  // output logic
  when(state === idle){
    io.cnt_en := 0.U;
  } .otherwise{
    io.cnt_en := 1.U;
  }
  io.valid := validReg;

  validReg := 0.U;

  // state machine
  switch(state){
    is(idle){
      when(io.rxd === 0.U){
        state := rec;
      }
    }
    is(rec){
      when(io.cnt_s === 7.U){
        state := idle;
        validReg := 1.U;
      } .otherwise{
        state := rec;
      }
    }
  }

}


/** counter class */
class Counter extends Module{
  
  val io = IO(new Bundle {
    val cnt_s = Output(UInt(3.W));
    val cnt_en = Input(UInt(1.W));
    })

  // internal variables
  val count = RegInit(0.U(3.W))


  // state machine
  when(io.cnt_en === 1.U){
    when(count === 7.U){
      count := 0.U;
    } .otherwise{
      count := count + 1.U;
    }
  }.otherwise{
    count := 0.U;
  }

  //output logic
  io.cnt_s := count;
}

/** shift register class */
class ShiftRegister extends Module{
  
  val io = IO(new Bundle {
    val rxd = Input(UInt(1.W));
    val data = Output(UInt(8.W));
    })

  // internal variables
  val dataReg = Reg(UInt(8.W));

  // functionality
  dataReg := Cat(dataReg(6, 0), io.rxd);
  io.data := dataReg;
}

/** 
  * The last warm-up task deals with a more complex component. Your goal is to design a serial receiver.
  * It scans an input line (“serial bus”) named rxd for serial transmissions of data bytes. A transmission 
  * begins with a start bit ‘0’ followed by 8 data bits. The most significant bit (MSB) is transmitted first. 
  * There is no parity bit and no stop bit. After the last data bit has been transferred a new transmission 
  * (beginning with a start bit, ‘0’) may immediately follow. If there is no new transmission the bus line 
  * goes high (‘1’, this is considered the “idle” bus signal). In this case the receiver waits until the next 
  * transmission begins. The outputs of the design are an 8-bit parallel data signal and a valid signal. 
  * The valid signal goes high (‘1’) for one clock cycle after the last serial bit has been transmitted, 
  * indicating that a new data byte is ready.
  */
class ReadSerial extends Module{
  
  val io = IO(new Bundle {
    val rxd = Input(UInt(1.W));
    val data = Output(UInt(8.W));
    val valid = Output(UInt(1.W));
    })


  // instanciation of modules
  val counter = Module(new Counter);
  val shiftReg = Module(new ShiftRegister);
  val controler = Module(new Controller)

  // connections between modules
  controler.io.rxd := io.rxd;
  controler.io.cnt_s := counter.io.cnt_s;

  counter.io.cnt_en := controler.io.cnt_en;

  shiftReg.io.rxd := io.rxd;
  

  // global I/O 
  io.valid := controler.io.valid;
  io.data := shiftReg.io.data;

}
