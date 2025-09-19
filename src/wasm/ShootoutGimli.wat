(module
  (type (;0;) (func (param i32)))
  (type (;1;) (func))
  (type (;2;) (func (result i32)))
  (import "wasi_snapshot_preview1" "proc_exit" (func (;0;) (type 0)))
  (func (;1;) (type 1))
  (func (;2;) (type 1)
    (local i32)
    block  ;; label = @1
      block  ;; label = @2
        i32.const 0
        i32.load offset=1028
        br_if 0 (;@2;)
        i32.const 0
        i32.const 1
        i32.store offset=1028
        call 1
        call 3
        local.set 0
        call 7
        local.get 0
        br_if 1 (;@1;)
        return
      end
      unreachable
    end
    local.get 0
    call 5
    unreachable)
  (func (;3;) (type 2) (result i32)
    (local i32 i32 i32 i32 i32 i32 i32 i32 i32 i32 i32 i32 i32 i32 i32 i32 i32 i32 i32 i32 i32 i32 i32 i32)
    global.get 0
    i32.const 48
    i32.sub
    local.tee 0
    global.set 0
    local.get 0
    i32.const 40
    i32.add
    local.tee 1
    i64.const 0
    i64.store
    local.get 0
    i32.const 32
    i32.add
    local.tee 2
    i64.const 0
    i64.store
    local.get 0
    i32.const 24
    i32.add
    local.tee 3
    i64.const 0
    i64.store
    local.get 0
    i32.const 16
    i32.add
    local.tee 4
    i64.const 0
    i64.store
    local.get 0
    i64.const 0
    i64.store offset=8
    local.get 0
    i64.const 0
    i64.store
    i32.const 0
    local.set 5
    local.get 0
    i32.const 0
    i32.load offset=1024
    call_indirect (type 0)
    call 8
    local.get 1
    i32.load
    local.set 1
    local.get 3
    i32.load
    local.set 6
    local.get 2
    i32.load
    local.set 2
    local.get 4
    i32.load
    local.set 7
    local.get 0
    i32.load offset=44
    local.set 3
    local.get 0
    i32.load offset=28
    local.set 8
    local.get 0
    i32.load offset=12
    local.set 9
    local.get 0
    i32.load offset=8
    local.set 10
    local.get 0
    i32.load offset=36
    local.set 4
    local.get 0
    i32.load offset=20
    local.set 11
    local.get 0
    i32.load offset=4
    local.set 12
    local.get 0
    i32.load
    local.set 13
    loop  ;; label = @1
      i32.const 24
      local.set 14
      loop  ;; label = @2
        local.get 8
        i32.const 9
        i32.rotl
        local.tee 8
        local.get 9
        i32.const 24
        i32.rotl
        local.tee 15
        local.get 3
        i32.or
        i32.const 1
        i32.shl
        i32.xor
        local.set 16
        local.get 3
        i32.const 1
        i32.shl
        local.get 8
        local.get 3
        i32.and
        i32.const 2
        i32.shl
        i32.xor
        local.set 17
        local.get 6
        i32.const 9
        i32.rotl
        local.tee 6
        local.get 10
        i32.const 24
        i32.rotl
        local.tee 18
        local.get 1
        i32.or
        i32.const 1
        i32.shl
        i32.xor
        local.set 19
        local.get 1
        i32.const 1
        i32.shl
        local.get 6
        local.get 1
        i32.and
        i32.const 2
        i32.shl
        i32.xor
        local.set 20
        local.get 4
        local.get 12
        i32.const 24
        i32.rotl
        local.tee 21
        local.get 11
        i32.const 9
        i32.rotl
        local.tee 22
        i32.and
        i32.const 3
        i32.shl
        i32.xor
        local.get 22
        i32.xor
        local.set 12
        local.get 22
        local.get 21
        local.get 4
        i32.or
        i32.const 1
        i32.shl
        i32.xor
        local.set 11
        local.get 4
        i32.const 1
        i32.shl
        local.get 22
        local.get 4
        i32.and
        i32.const 2
        i32.shl
        i32.xor
        local.set 23
        local.get 2
        local.get 13
        i32.const 24
        i32.rotl
        local.tee 22
        local.get 7
        i32.const 9
        i32.rotl
        local.tee 4
        i32.and
        i32.const 3
        i32.shl
        i32.xor
        local.get 4
        i32.xor
        local.set 13
        local.get 4
        local.get 22
        local.get 2
        i32.or
        i32.const 1
        i32.shl
        i32.xor
        local.set 7
        local.get 2
        i32.const 1
        i32.shl
        local.get 4
        local.get 2
        i32.and
        i32.const 2
        i32.shl
        i32.xor
        local.set 2
        local.get 3
        local.get 15
        local.get 8
        i32.and
        i32.const 3
        i32.shl
        i32.xor
        local.get 8
        i32.xor
        local.tee 3
        local.set 9
        local.get 1
        local.get 18
        local.get 6
        i32.and
        i32.const 3
        i32.shl
        i32.xor
        local.get 6
        i32.xor
        local.tee 1
        local.set 10
        block  ;; label = @3
          block  ;; label = @4
            block  ;; label = @5
              local.get 14
              i32.const 3
              i32.and
              br_table 0 (;@5;) 2 (;@3;) 1 (;@4;) 2 (;@3;)
            end
            local.get 12
            local.get 14
            i32.const -1640531712
            i32.or
            i32.xor
            local.set 4
            local.get 1
            local.set 9
            local.get 3
            local.set 10
            local.get 13
            local.set 12
            local.get 4
            local.set 13
            br 1 (;@3;)
          end
          local.get 12
          local.set 9
          local.get 13
          local.set 10
          local.get 3
          local.set 12
          local.get 1
          local.set 13
        end
        local.get 16
        local.get 15
        i32.xor
        local.set 8
        local.get 17
        local.get 15
        i32.xor
        local.set 3
        local.get 19
        local.get 18
        i32.xor
        local.set 6
        local.get 20
        local.get 18
        i32.xor
        local.set 1
        local.get 11
        local.get 21
        i32.xor
        local.set 11
        local.get 23
        local.get 21
        i32.xor
        local.set 4
        local.get 7
        local.get 22
        i32.xor
        local.set 7
        local.get 2
        local.get 22
        i32.xor
        local.set 2
        local.get 14
        i32.const -1
        i32.add
        local.tee 14
        br_if 0 (;@2;)
      end
      local.get 5
      i32.const 1
      i32.add
      local.tee 5
      i32.const 10000
      i32.ne
      br_if 0 (;@1;)
    end
    local.get 0
    local.get 2
    i32.store offset=32
    local.get 0
    local.get 7
    i32.store offset=16
    local.get 0
    local.get 13
    i32.store
    local.get 0
    local.get 4
    i32.store offset=36
    local.get 0
    local.get 11
    i32.store offset=20
    local.get 0
    local.get 12
    i32.store offset=4
    local.get 0
    local.get 1
    i32.store offset=40
    local.get 0
    local.get 6
    i32.store offset=24
    local.get 0
    local.get 10
    i32.store offset=8
    local.get 0
    local.get 3
    i32.store offset=44
    local.get 0
    local.get 8
    i32.store offset=28
    local.get 0
    local.get 9
    i32.store offset=12
    call 8
    local.get 0
    i32.const 0
    i32.load offset=1024
    call_indirect (type 0)
    local.get 0
    i32.const 48
    i32.add
    global.set 0
    i32.const 0)
  (func (;4;) (type 0) (param i32))
  (func (;5;) (type 0) (param i32)
    local.get 0
    call 0
    unreachable)
  (func (;6;) (type 1))
  (func (;7;) (type 1)
    call 6
    call 6)
  (func (;8;) (type 1)
    return)
  (table (;0;) 2 2 funcref)
  (memory (;0;) 2)
  (global (;0;) (mut i32) (i32.const 66576))
  (export "memory" (memory 0))
  (export "_start" (func 2))
  (export "start" (func 8))
  (export "end" (func 8))
  (elem (;0;) (i32.const 1) func 4)
  (data (;0;) (i32.const 1024) "\01\00\00\00"))
