use sample_rust::{add, mul};

#[test]
fn test_add() { assert_eq!(add(2, 3), 5); }

#[test]
fn test_mul() { assert_eq!(mul(3, 4), 12); }
